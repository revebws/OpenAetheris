package dev.aetheris.mc189.perf.packs;

import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.boot.Pictures;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class PackList {
   public static final boolean ON = Opt.enabled("packlist");
   static final int ICON = 256;
   private static final int THREADS = 8;
   private static final int FEW = 2;
   private static final int MANY = 10;
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static boolean on = true;
   private static List<PackList.Later<Object>> waiting;
   private static Thread owner;

   private PackList() {
   }

   public static boolean on() {
      return ON && on;
   }

   public static void pair(boolean want) {
      on = want;
   }

   public static synchronized boolean begin() {
      if (on() && waiting == null) {
         waiting = new ArrayList<>();
         owner = Thread.currentThread();
         return true;
      } else {
         return false;
      }
   }

   public static synchronized boolean later(Object pack, PackList.Read read) {
      if (waiting != null && owner == Thread.currentThread()) {
         waiting.add(new PackList.Later<>(pack, read));
         return true;
      } else {
         return false;
      }
   }

   public static List<Object> end() {
      List<PackList.Later<Object>> all;
      synchronized (PackList.class) {
         all = waiting;
         waiting = null;
         owner = null;
      }

      long start = System.nanoTime();
      int threads = read(all, Math.min(8, Runtime.getRuntime().availableProcessors()));
      List<Object> bad = new ArrayList<>();

      for (PackList.Later<Object> l : all) {
         if (l.fault instanceof Error e) {
            throw e;
         }

         if (l.fault != null) {
            bad.add(l.pack);
         }
      }

      if (all.size() >= 10) {
         LOGGER.info(
            "[packlist] {} resource packs read in {} ms by {} threads, {} of them cannot be used",
            all.size(),
            (System.nanoTime() - start) / 1000000L,
            threads,
            bad.size()
         );
      }

      return bad;
   }

   private static int read(List<PackList.Later<Object>> all, int most) {
      AtomicInteger next = new AtomicInteger();
      Runnable work = () -> {
         for (int i = next.getAndIncrement(); i < all.size(); i = next.getAndIncrement()) {
            all.get(i).run();
         }
      };
      if (!all.isEmpty()) {
         all.get(next.getAndIncrement()).run();
      }

      Thread[] helpers = new Thread[Math.max(0, Math.min(most, all.size() - 1) - 1)];
      if (all.size() <= 2) {
         helpers = new Thread[0];
      }

      for (int i = 0; i < helpers.length; i++) {
         helpers[i] = new Thread(work, "Aetheris pack list " + (i + 1));
         helpers[i].setDaemon(true);
         helpers[i].start();
      }

      work.run();
      boolean interrupted = false;

      for (Thread t : helpers) {
         while (t.isAlive()) {
            try {
               t.join();
            } catch (InterruptedException var11) {
               interrupted = true;
            }
         }
      }

      if (interrupted) {
         Thread.currentThread().interrupt();
      }

      return helpers.length + 1;
   }

   public static BufferedImage small(BufferedImage icon) {
      if (icon != null && on() && Math.max(icon.getWidth(), icon.getHeight()) > 256) {
         int w = icon.getWidth();
         int h = icon.getHeight();
         int longer = Math.max(w, h);
         int tw = Math.max(1, (int)(w * 256L / longer));
         int th = Math.max(1, (int)(h * 256L / longer));
         BufferedImage out = new BufferedImage(tw, th, 2);
         int[] row = new int[tw];
         int[] from = new int[(h / th + 1) * w];

         for (int y = 0; y < th; y++) {
            int y0 = (int)((long)y * h / th);
            int rows = (int)((y + 1L) * h / th) - y0;
            if (!Pictures.argb(icon, 0, y0, w, rows, from, 0, w)) {
               icon.getRGB(0, y0, w, rows, from, 0, w);
            }

            for (int x = 0; x < tw; x++) {
               int x0 = (int)((long)x * w / tw);
               int x1 = (int)((x + 1L) * w / tw);
               long sa = 0L;
               long sr = 0L;
               long sg = 0L;
               long sb = 0L;

               for (int j = 0; j < rows; j++) {
                  for (int i = x0; i < x1; i++) {
                     int c = from[j * w + i];
                     int alpha = c >>> 24;
                     sa += alpha;
                     sr += alpha * (c >> 16 & 0xFF);
                     sg += alpha * (c >> 8 & 0xFF);
                     sb += alpha * (c & 0xFF);
                  }
               }

               int n = rows * (x1 - x0);
               row[x] = sa == 0L
                  ? 0
                  : (int)((sa + n / 2) / n) << 24 | (int)((sr + sa / 2L) / sa) << 16 | (int)((sg + sa / 2L) / sa) << 8 | (int)((sb + sa / 2L) / sa);
            }

            out.setRGB(0, y, tw, 1, row, 0, tw);
         }

         return out;
      } else {
         return icon;
      }
   }

   private static final class Later<E> {
      final E pack;
      final PackList.Read read;
      Throwable fault;

      Later(E pack, PackList.Read read) {
         this.pack = pack;
         this.read = read;
      }

      void run() {
         try {
            this.read.read();
         } catch (Throwable var2) {
            this.fault = var2;
         }
      }
   }

   public interface Read {
      void read() throws Throwable;
   }
}
