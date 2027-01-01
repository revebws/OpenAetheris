package dev.aetheris.mc189.perf.boot;

import dev.aetheris.mc189.startup.StartupTimeline;

public final class BootOverlap {
   private static Thread thread;
   private static volatile Throwable failure;
   private static volatile long registerMicros;

   private BootOverlap() {
   }

   public static void start(Runnable register) {
      Thread t = new Thread(() -> {
         long t0 = System.nanoTime();

         try {
            register.run();
         } catch (Throwable var4) {
            failure = var4;
         }

         registerMicros = (System.nanoTime() - t0) / 1000L;
      }, "Aetheris bootstrap");
      t.setDaemon(true);
      thread = t;
      t.start();
   }

   public static void join() {
      Thread t = thread;
      if (t != null) {
         thread = null;
         long t0 = System.nanoTime();
         boolean interrupted = false;

         while (true) {
            try {
               t.join();
               break;
            } catch (InterruptedException var5) {
               interrupted = true;
            }
         }

         if (interrupted) {
            Thread.currentThread().interrupt();
         }

         StartupTimeline.phase("bootoverlap.register", registerMicros);
         StartupTimeline.phase("bootoverlap.wait", (System.nanoTime() - t0) / 1000L);
         BlockStates.report();
         Throwable f = failure;
         if (f != null) {
            failure = null;
            if (f instanceof RuntimeException) {
               throw (RuntimeException)f;
            } else if (f instanceof Error) {
               throw (Error)f;
            } else {
               throw new RuntimeException(f);
            }
         }
      }
   }
}
