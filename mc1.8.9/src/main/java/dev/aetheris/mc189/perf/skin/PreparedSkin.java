package dev.aetheris.mc189.perf.skin;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Semaphore;
import java.util.concurrent.atomic.AtomicInteger;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.FileImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;

public final class PreparedSkin implements Runnable {
   private static final Semaphore SLOTS = new Semaphore(64);
   private static final ThreadLocal<PreparedSkin> CURRENT = new ThreadLocal<>();
   private static final AtomicInteger USED = new AtomicInteger();
   private static final AtomicInteger UNUSED = new AtomicInteger();
   private static final AtomicInteger REPEATS = new AtomicInteger();
   private static final Map<File, Boolean> RECENT = new LinkedHashMap<File, Boolean>(128, 0.75F, true) {
      @Override
      protected boolean removeEldestEntry(Entry<File, Boolean> eldest) {
         return this.size() > 512;
      }
   };
   private final Runnable task;
   private final File file;
   private BufferedImage image;

   private PreparedSkin(Runnable task, File file, BufferedImage image) {
      this.task = task;
      this.file = file;
      this.image = image;
   }

   public static Runnable prepare(Runnable task, File directory, String hash) {
      if (directory != null && hash != null && hash.length() >= 56 && hash.length() <= 64) {
         for (int i = 0; i < hash.length(); i++) {
            char c = hash.charAt(i);
            if ((c < '0' || c > '9') && (c < 'a' || c > 'f')) {
               return task;
            }
         }

         File file = new File(new File(directory, hash.substring(0, 2)), hash);
         synchronized (RECENT) {
            if (RECENT.get(file) != null) {
               REPEATS.incrementAndGet();
               return task;
            }
         }

         return decodeTask(task, file);
      } else {
         return task;
      }
   }

   static Runnable decodeTask(Runnable task, File file) {
      if (!SLOTS.tryAcquire()) {
         return task;
      } else {
         boolean queued = false;

         Runnable var15;
         try {
            if (!file.isFile() || file.length() > 65536L) {
               return task;
            }

            BufferedImage image = decode(file);
            if (image != null) {
               PreparedSkin result = new PreparedSkin(task, file, image);
               synchronized (RECENT) {
                  RECENT.put(file, Boolean.TRUE);
               }

               queued = true;
               return result;
            }

            var15 = task;
         } catch (RuntimeException | IOException var12) {
            return task;
         } finally {
            if (!queued) {
               SLOTS.release();
            }
         }

         return var15;
      }
   }

   public static BufferedImage read(File file) {
      byte[] bytes;
      try {
         bytes = Files.readAllBytes(file.toPath());
      } catch (OutOfMemoryError | IOException var5) {
         return null;
      }

      BufferedImage image = null;

      try {
         image = ImageIO.read(new MemoryCacheImageInputStream(new ByteArrayInputStream(bytes)));
      } catch (RuntimeException | OutOfMemoryError | IOException var4) {
      }

      if (image == null) {
         file.delete();
      }

      return image;
   }

   private static BufferedImage decode(File file) throws IOException {
      BufferedImage var5;
      try (FileImageInputStream input = new FileImageInputStream(file)) {
         Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
         if (!readers.hasNext()) {
            return null;
         }

         ImageReader reader = readers.next();

         try {
            if (!"png".equalsIgnoreCase(reader.getFormatName())) {
               return null;
            }

            reader.setInput(input, true, true);
            int h = reader.getHeight(0);
            if (reader.getWidth(0) != 64 || h != 32 && h != 64) {
               return null;
            }

            var5 = reader.read(0);
         } finally {
            reader.dispose();
         }
      }

      return var5;
   }

   @Override
   public void run() {
      PreparedSkin previous = CURRENT.get();
      CURRENT.set(this);

      try {
         this.task.run();
      } finally {
         if (previous == null) {
            CURRENT.remove();
         } else {
            CURRENT.set(previous);
         }

         if (this.image != null) {
            UNUSED.incrementAndGet();
         }

         this.image = null;
         SLOTS.release();
      }
   }

   public static BufferedImage take(File file) {
      PreparedSkin prepared = CURRENT.get();
      if (prepared != null && prepared.image != null && prepared.file.equals(file)) {
         BufferedImage result = prepared.image;
         prepared.image = null;
         USED.incrementAndGet();
         return result;
      } else {
         return null;
      }
   }

   public static void forget(File file) {
      synchronized (RECENT) {
         RECENT.remove(file);
      }
   }

   public static int used() {
      return USED.get();
   }

   public static int unused() {
      return UNUSED.get();
   }

   public static int repeats() {
      return REPEATS.get();
   }
}
