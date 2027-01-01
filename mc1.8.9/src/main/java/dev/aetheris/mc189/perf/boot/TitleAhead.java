package dev.aetheris.mc189.perf.boot;

import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.startup.StartupTimeline;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

public final class TitleAhead {
   private static final long PATIENCE_MS = 2000L;
   private static FutureTask<String> processor;

   private TitleAhead() {
   }

   public static void start(Callable<String> name) {
      FutureTask<String> task = new FutureTask<>(name);
      Thread t = new Thread(() -> {
         long t0 = System.nanoTime();
         task.run();
         long t1 = System.nanoTime();

         try {
            Paint.loadFonts();
         } catch (Throwable var6) {
         }

         StartupTimeline.phase("titleahead.processor", (t1 - t0) / 1000L);
         StartupTimeline.phase("titleahead.fonts", (System.nanoTime() - t1) / 1000L);
      }, "Aetheris title ahead");
      t.setDaemon(true);
      processor = task;
      t.start();
   }

   public static String processor() {
      FutureTask<String> task = processor;
      if (task == null) {
         return null;
      } else {
         try {
            return task.get(2000L, TimeUnit.MILLISECONDS);
         } catch (InterruptedException var2) {
            Thread.currentThread().interrupt();
         } catch (TimeoutException | ExecutionException var3) {
         }

         return null;
      }
   }
}
