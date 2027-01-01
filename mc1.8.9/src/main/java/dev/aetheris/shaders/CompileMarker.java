package dev.aetheris.shaders;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;

public final class CompileMarker {
   private static final int MAX_NAME_BYTES = 4096;
   private final Path file;
   private FileChannel channel;
   private FileLock lock;

   public CompileMarker(Path file) {
      this.file = file;
   }

   public synchronized void begin(String pack) {
      this.end();

      try {
         Files.createDirectories(this.file.toAbsolutePath().getParent());
         this.channel = FileChannel.open(this.file, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
         this.lock = this.channel.tryLock();
         if (this.lock == null) {
            this.close();
            return;
         }

         this.channel.truncate(0L);
         ByteBuffer b = ByteBuffer.wrap(pack.getBytes(StandardCharsets.UTF_8));

         while (b.hasRemaining()) {
            this.channel.write(b);
         }

         this.channel.force(true);
      } catch (RuntimeException | IOException var3) {
         this.close();
      }
   }

   public synchronized void end() {
      if (this.lock != null) {
         try {
            this.channel.truncate(0L);
         } catch (IOException var2) {
         }

         this.close();
         this.delete();
      }
   }

   private void delete() {
      try {
         Files.deleteIfExists(this.file);
      } catch (RuntimeException | IOException var2) {
      }
   }

   private void close() {
      try {
         if (this.channel != null) {
            this.channel.close();
         }
      } catch (IOException var2) {
      }

      this.channel = null;
      this.lock = null;
   }

   public String takeLeftover() {
      return this.leftover(true);
   }

   public String leftover() {
      return this.leftover(false);
   }

   private synchronized String leftover(boolean take) {
      if (this.lock == null && Files.isRegularFile(this.file)) {
         String name;
         try {
            label80: {
               Object b;
               try (FileChannel c = FileChannel.open(this.file, StandardOpenOption.READ, StandardOpenOption.WRITE)) {
                  FileLock l = c.tryLock();
                  if (l != null) {
                     ByteBuffer bx = ByteBuffer.allocate((int)Math.min(4096L, c.size()));

                     while (bx.hasRemaining() && c.read(bx) > 0) {
                     }

                     name = new String(bx.array(), 0, bx.position(), StandardCharsets.UTF_8).trim();
                     if (take) {
                        c.truncate(0L);
                     }
                     break label80;
                  }

                  b = null;
               }

               return (String)b;
            }
         } catch (RuntimeException | IOException var8) {
            return null;
         }

         if (take) {
            this.delete();
         }

         return name.isEmpty() ? null : name;
      } else {
         return null;
      }
   }
}
