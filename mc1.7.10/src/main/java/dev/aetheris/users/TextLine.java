package dev.aetheris.users;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

final class TextLine implements UserLink.Line {
   static final int LARGEST = 262144;
   private static final int CONNECT_MS = 5000;
   private static final int ANSWER_MS = 10000;
   private static final int CONTINUED = 0;
   private static final int TEXT = 1;
   private static final int CLOSE = 8;
   private static final int PING = 9;
   private static final int PONG = 10;
   private final Socket socket;
   private final DataInputStream in;
   private final OutputStream out;
   private final UserLink.Heard heard;
   private final SecureRandom random = new SecureRandom();
   private final AtomicBoolean over = new AtomicBoolean();

   private TextLine(Socket socket, UserLink.Heard heard) throws IOException {
      this.socket = socket;
      this.in = new DataInputStream(new BufferedInputStream(socket.getInputStream(), 4096));
      this.out = socket.getOutputStream();
      this.heard = heard;
   }

   static TextLine open(String address, String agent, int silentMs, UserLink.Heard heard) throws IOException {
      URI to = URI.create(address);
      boolean plain = "ws".equals(to.getScheme());
      if (plain ? "127.0.0.1".equals(to.getHost()) : "wss".equals(to.getScheme())) {
         int port = to.getPort() > 0 ? to.getPort() : (plain ? 80 : 443);
         Socket socket = connect(to.getHost(), port);

         try {
            socket.setTcpNoDelay(true);
            socket.setSoTimeout(10000);
            if (!plain) {
               SSLSocket safe = (SSLSocket)((SSLSocketFactory)SSLSocketFactory.getDefault()).createSocket(socket, to.getHost(), port, true);
               SSLParameters p = safe.getSSLParameters();
               p.setEndpointIdentificationAlgorithm("HTTPS");
               safe.setSSLParameters(p);
               safe.startHandshake();
               socket = safe;
            }

            TextLine line = new TextLine(socket, heard);
            line.greet(to, port, agent);
            socket.setSoTimeout(silentMs);
            Thread reader = new Thread(line::read, "Aetheris logos, reading");
            reader.setDaemon(true);
            reader.start();
            return line;
         } catch (RuntimeException | IOException var10) {
            socket.close();
            throw var10;
         }
      } else {
         throw new IOException("not an address for this");
      }
   }

   private static Socket connect(String host, int port) throws IOException {
      IOException first = null;

      for (InetAddress a : InetAddress.getAllByName(host)) {
         Socket s = new Socket();

         try {
            s.connect(new InetSocketAddress(a, port), 5000);
            return s;
         } catch (IOException var9) {
            s.close();
            first = first == null ? var9 : first;
         }
      }

      throw first == null ? new IOException("no address") : first;
   }

   private void greet(URI to, int port, String agent) throws IOException {
      byte[] nonce = new byte[16];
      this.random.nextBytes(nonce);
      String key = Base64.getEncoder().encodeToString(nonce);
      String host = to.getPort() > 0 ? to.getHost() + ":" + port : to.getHost();
      this.out
         .write(
            ("GET "
                  + to.getRawPath()
                  + " HTTP/1.1\r\nHost: "
                  + host
                  + "\r\nUser-Agent: "
                  + agent
                  + "\r\nUpgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Version: 13\r\nSec-WebSocket-Key: "
                  + key
                  + "\r\n\r\n")
               .getBytes(StandardCharsets.US_ASCII)
         );
      this.out.flush();
      String status = headerLine(this.in);
      String accept = "";
      int lines = 0;

      for (String h = headerLine(this.in); !h.isEmpty(); h = headerLine(this.in)) {
         int colon = h.indexOf(58);
         if (colon > 0 && h.substring(0, colon).equalsIgnoreCase("Sec-WebSocket-Accept")) {
            accept = h.substring(colon + 1).trim();
         }

         if (++lines > 100) {
            throw new IOException("too many headers");
         }
      }

      if (!status.startsWith("HTTP/1.1 101")) {
         throw new IOException(status.length() >= 12 ? "HTTP " + status.substring(9, 12) : "no HTTP");
      } else if (!accept.equals(accepted(key))) {
         throw new IOException("no WebSocket");
      }
   }

   static String accepted(String key) {
      try {
         byte[] sum = MessageDigest.getInstance("SHA-1").digest((key + "258EAFA5-E914-47DA-95CA-C5AB0DC85B11").getBytes(StandardCharsets.US_ASCII));
         return Base64.getEncoder().encodeToString(sum);
      } catch (GeneralSecurityException var2) {
         throw new IllegalStateException(var2);
      }
   }

   private static String headerLine(InputStream in) throws IOException {
      StringBuilder s = new StringBuilder();

      for (int c = in.read(); c != 10; c = in.read()) {
         if (c < 0 || s.length() > 4096) {
            throw new IOException("no answer");
         }

         if (c != 13) {
            s.append((char)c);
         }
      }

      return s.toString();
   }

   private void read() {
      int code = 1006;

      try {
         byte[] text = null;

         while (true) {
            int first = this.in.readUnsignedByte();
            int length = this.in.readUnsignedByte();
            int kind = first & 15;
            boolean last = (first & 128) != 0;
            if ((first & 112) == 0 && (length & 128) == 0) {
               long size = length < 126 ? length : (length == 126 ? this.in.readUnsignedShort() : this.in.readLong());
               if (size >= 0L && size + (text == null ? 0 : text.length) <= 262144L) {
                  byte[] body = new byte[(int)size];
                  this.in.readFully(body);
                  if (kind == 8) {
                     code = body.length >= 2 ? (body[0] & 255) << 8 | body[1] & 255 : 1005;
                     this.frame(8, body.length >= 2 ? Arrays.copyOf(body, 2) : body);
                     break;
                  }

                  if (kind == 9) {
                     this.frame(10, body);
                  } else if (kind == 1 && text == null || kind == 0 && text != null) {
                     int had = text == null ? 0 : text.length;
                     byte[] whole = had == 0 ? body : Arrays.copyOf(text, had + body.length);
                     if (had > 0) {
                        System.arraycopy(body, 0, whole, had, body.length);
                     }

                     text = last ? null : whole;
                     if (last) {
                        this.heard.text(this, new String(whole, StandardCharsets.UTF_8));
                     }
                  } else if (kind != 10) {
                     throw new IOException("not expected");
                  }
                  continue;
               }

               throw new IOException("too long");
            }

            throw new IOException("not a frame for a client");
         }
      } catch (RuntimeException | IOException var12) {
      }

      this.end(code);
   }

   private void end(int code) {
      try {
         this.socket.close();
      } catch (IOException var3) {
      }

      if (this.over.compareAndSet(false, true)) {
         this.heard.over(this, code);
      }
   }

   @Override
   public void send(String text) throws IOException {
      this.frame(1, text.getBytes(StandardCharsets.UTF_8));
   }

   private synchronized void frame(int kind, byte[] body) throws IOException {
      int n = body.length;
      if (n > 65535) {
         throw new IOException("too long");
      } else {
         int head = n < 126 ? 6 : 8;
         byte[] f = new byte[head + n];
         f[0] = (byte)(128 | kind);
         f[1] = (byte)(128 | (n < 126 ? n : 126));
         if (n >= 126) {
            f[2] = (byte)(n >> 8);
            f[3] = (byte)n;
         }

         byte[] mask = new byte[4];
         this.random.nextBytes(mask);
         System.arraycopy(mask, 0, f, head - 4, 4);

         for (int i = 0; i < n; i++) {
            f[head + i] = (byte)(body[i] ^ mask[i & 3]);
         }

         this.out.write(f);
         this.out.flush();
      }
   }

   @Override
   public void close() {
      this.over.set(true);

      try {
         this.frame(8, new byte[]{3, -24});
      } catch (IOException var2) {
      }

      this.end(1000);
   }
}
