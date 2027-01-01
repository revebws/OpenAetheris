package dev.aetheris.mc189.perf.frame;

import java.lang.ref.WeakReference;
import java.util.Queue;

public final class MenuSync {
   private static long next;
   private static long sleepNanos = 1000000L;
   static final long REST_NANOS = 33000000L;
   private static WeakReference<Object> joining = new WeakReference<>(null);
   private static long restUntil;

   private MenuSync() {
   }

   public static void sync(int fps, Queue<?> tasks) {
      if (fps > 0 && !FrameLimit.menu(fps, () -> pending(tasks))) {
         long period = 1000000000L / fps;
         long now = System.nanoTime();
         if (next - now > period) {
            next = now + period;
         }

         try {
            while (next - now > sleepNanos && !pending(tasks)) {
               Thread.sleep(1L);
               long after = System.nanoTime();
               sleepNanos = sleepNanos + (after - now - sleepNanos) / 8L;
               now = after;
            }

            while (next - now > 0L && !pending(tasks)) {
               Thread.yield();
               now = System.nanoTime();
            }
         } catch (InterruptedException var8) {
            Thread.currentThread().interrupt();
         }

         next = Math.max(next + period, now);
      }
   }

   public static boolean rest(Queue<?> tasks, Object loading) {
      long now = System.nanoTime();
      if (joining.get() != loading) {
         joining = new WeakReference<>(loading);
         restUntil = now + 33000000L;
      }

      try {
         while (tasks.isEmpty() && restUntil - now > 0L) {
            tasks.wait(1L);
            now = System.nanoTime();
         }
      } catch (InterruptedException var5) {
         Thread.currentThread().interrupt();
      }

      return tasks.isEmpty();
   }

   private static boolean pending(Queue<?> tasks) {
      synchronized (tasks) {
         return !tasks.isEmpty();
      }
   }
}
