package dev.aetheris.mc189.discord;

import java.io.Closeable;
import java.io.EOFException;
import java.io.IOException;
import java.io.RandomAccessFile;
import java.net.UnixDomainSocketAddress;
import java.nio.ByteBuffer;
import java.nio.channels.SocketChannel;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.UnaryOperator;

abstract class DiscordPipe implements Closeable {
   private static final boolean WINDOWS = System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows");
   private static final String[] SANDBOXES = new String[]{
      "", "app/com.discordapp.Discord/", "app/com.discordapp.DiscordCanary/", "app/dev.vencord.Vesktop/", "snap.discord/", "snap.discord-canary/"
   };

   abstract void write(byte[] var1) throws IOException;

   abstract void readFully(byte[] var1) throws IOException;

   static List<String> names() {
      return WINDOWS ? pipes() : sockets(System::getenv);
   }

   static DiscordPipe open(String name) throws IOException {
      return (DiscordPipe)(WINDOWS ? new DiscordPipe.Pipe(name) : new DiscordPipe.Socket(name));
   }

   private static List<String> pipes() {
      List<String> all = new ArrayList<>();

      for (int i = 0; i < 10; i++) {
         all.add("\\\\.\\pipe\\discord-ipc-" + i);
      }

      return all;
   }

   static List<String> sockets(UnaryOperator<String> env) {
      String folder = "/tmp";

      for (String name : new String[]{"XDG_RUNTIME_DIR", "TMPDIR", "TMP", "TEMP"}) {
         String value = env.apply(name);
         if (value != null && value.startsWith("/")) {
            folder = value;
            break;
         }
      }

      folder = folder.endsWith("/") ? folder : folder + "/";
      List<String> all = new ArrayList<>();

      for (String below : SANDBOXES) {
         for (int i = 0; i < 10; i++) {
            all.add(folder + below + "discord-ipc-" + i);
         }
      }

      return all;
   }

   private static final class Pipe extends DiscordPipe {
      private final RandomAccessFile file;

      Pipe(String name) throws IOException {
         this.file = new RandomAccessFile(name, "rw");
      }

      @Override
      void write(byte[] bytes) throws IOException {
         this.file.write(bytes);
      }

      @Override
      void readFully(byte[] bytes) throws IOException {
         this.file.readFully(bytes);
      }

      @Override
      public void close() throws IOException {
         this.file.close();
      }
   }

   static final class Socket extends DiscordPipe {
      private final SocketChannel channel;

      Socket(String name) throws IOException {
         this.channel = SocketChannel.open(UnixDomainSocketAddress.of(name));
      }

      @Override
      void write(byte[] bytes) throws IOException {
         ByteBuffer b = ByteBuffer.wrap(bytes);

         while (b.hasRemaining()) {
            this.channel.write(b);
         }
      }

      @Override
      void readFully(byte[] bytes) throws IOException {
         ByteBuffer b = ByteBuffer.wrap(bytes);

         while (b.hasRemaining()) {
            if (this.channel.read(b) < 0) {
               throw new EOFException();
            }
         }
      }

      @Override
      public void close() throws IOException {
         this.channel.close();
      }
   }
}
