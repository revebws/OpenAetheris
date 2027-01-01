package dev.aetheris.mc189.uitest;

import java.io.ByteArrayOutputStream;
import java.io.Closeable;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.MulticastSocket;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import javax.naming.CommunicationException;
import javax.naming.InterruptedNamingException;
import javax.naming.NameNotFoundException;
import javax.naming.NamingException;
import javax.naming.directory.Attributes;
import javax.naming.directory.BasicAttributes;

public final class StandIns {
   private static final StandIns DESKTOP = new StandIns();
   private static volatile StandIns.Slow outside = new StandIns.Slow(true);
   private static volatile StandIns.Names names;

   private StandIns() {
   }

   static boolean inPlace(Class<?> of) {
      return StandIns.InPlace.class.isAssignableFrom(of);
   }

   static void open(StandIns.Slow by) {
      outside = by;
   }

   public static StandIns getDesktop() {
      return DESKTOP;
   }

   public void browse(URI link) {
      outside.call("browse " + link);
   }

   public static void folder(File dir) {
      outside.call("open " + dir.getName());
   }

   public static Attributes record(String question) throws NamingException {
      StandIns.Names ours = names;
      if (ours == null) {
         throw new NameNotFoundException(question);
      } else {
         return ours.ask(question);
      }
   }

   public static MulticastSocket lanSearch(int port) throws IOException {
      return new MulticastSocket(new InetSocketAddress(local(), port)) {
         @Override
         public void joinGroup(InetAddress group) {
         }

         @Override
         public void leaveGroup(InetAddress group) {
         }
      };
   }

   static int closedPort() throws IOException {
      int var1;
      try (ServerSocket s = new ServerSocket(0, 1, local())) {
         var1 = s.getLocalPort();
      }

      return var1;
   }

   private static InetAddress local() throws IOException {
      return InetAddress.getByName("127.0.0.1");
   }

   private static void start(String name, Runnable run) {
      Thread t = new Thread(run, name);
      t.setDaemon(true);
      t.start();
   }

   public interface InPlace {
   }

   static final class Names implements Closeable {
      final List<String> asked = new CopyOnWriteArrayList<>();
      private volatile int port;

      Names() {
         StandIns.names = this;
      }

      void answer(int port) {
         this.port = port;
      }

      void beSilent() {
         this.port = 0;
      }

      private Attributes ask(String question) throws NamingException {
         this.asked.add(question);
         nobody();
         int to = this.port;
         if (to == 0) {
            nobody();
            throw new CommunicationException("no name server answers");
         } else {
            return new BasicAttributes("SRV", "0 5 " + to + " localhost.", true);
         }
      }

      private static void nobody() throws NamingException {
         try {
            Thread.sleep(1000L);
         } catch (InterruptedException var1) {
            throw new InterruptedNamingException();
         }
      }

      @Override
      public void close() {
         StandIns.names = null;
      }
   }

   static final class OldServer implements Closeable {
      static final String SAYS = "Aetheris old server";
      final List<String> got = new CopyOnWriteArrayList<>();
      final int port;
      private final ServerSocket socket;

      OldServer(int port) throws IOException {
         this.socket = new ServerSocket(port, 5, StandIns.local());
         this.port = this.socket.getLocalPort();
         StandIns.start("aetheris-uitest-server", this::serve);
      }

      InetAddress address() {
         return this.socket.getInetAddress();
      }

      private void serve() {
         while (!this.socket.isClosed()) {
            try (Socket game = this.socket.accept()) {
               game.setSoTimeout(5000);
               DataInputStream in = new DataInputStream(game.getInputStream());
               int first = in.readUnsignedByte();
               if (first == 254) {
                  this.got.add("old ping");
                  String s = "§1\u000078\u00001.6.4\u0000Aetheris old server\u00003\u000020";
                  ByteArrayOutputStream whole = new ByteArrayOutputStream();
                  DataOutputStream out = new DataOutputStream(whole);
                  out.writeByte(255);
                  out.writeShort(s.length());
                  out.writeChars(s);
                  game.getOutputStream().write(whole.toByteArray());

                  while (in.read() >= 0) {
                  }
               } else {
                  in.readUnsignedByte();
                  in.readUnsignedByte();
                  String host = new String(in.readNBytes(in.readUnsignedByte()), StandardCharsets.UTF_8);
                  int port = in.readUnsignedShort();
                  this.got.add((in.readUnsignedByte() == 1 ? "ping to " : "join to ") + host + ":" + port);
               }
            } catch (IOException var9) {
            }
         }
      }

      @Override
      public void close() throws IOException {
         this.socket.close();
      }
   }

   static final class Slow {
      final List<String> calls = new CopyOnWriteArrayList<>();
      private final CountDownLatch answers;

      Slow(boolean atOnce) {
         this.answers = new CountDownLatch(atOnce ? 0 : 1);
      }

      void answer() {
         this.answers.countDown();
      }

      void call(String what) {
         this.calls.add(Thread.currentThread().getName() + ": " + what);

         try {
            this.answers.await(5L, TimeUnit.SECONDS);
         } catch (InterruptedException var3) {
            Thread.currentThread().interrupt();
         }
      }
   }
}
