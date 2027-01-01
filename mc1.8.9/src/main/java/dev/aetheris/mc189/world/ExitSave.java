package dev.aetheris.mc189.world;

import java.lang.ref.WeakReference;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class ExitSave {
   public static final ExitSave GAME = new ExitSave(3000L, 15000L, 60000L);
   static final long LOGOUT_MS = 1000L;
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static volatile long chunksWritten;
   private final long leastMs;
   private final long quietMs;
   private final long mostMs;
   private WeakReference<ExitSave.World> stopping = new WeakReference<>(null);
   private long crashNanos;
   private volatile ExitSave.World savesItself;

   ExitSave(long leastMs, long quietMs, long mostMs) {
      this.leastMs = leastMs;
      this.quietMs = quietMs;
      this.mostMs = mostMs;
   }

   public void ready() {
      this.await(null);
   }

   public static void chunkWritten() {
      chunksWritten++;
   }

   public void stopping(ExitSave.World world) {
      this.stopping = new WeakReference<>(world);
   }

   public void crash(boolean begins) {
      this.crashNanos = begins ? System.nanoTime() | 1L : 0L;
   }

   public boolean logoutOver() {
      return this.crashNanos != 0L && System.nanoTime() - this.crashNanos > 1000000000L;
   }

   public void beforeExit(ExitSave.World open, boolean serverCrashed) {
      try {
         boolean stop = open != null && !serverCrashed && open.aetheris$open();
         ExitSave.World world = stop ? open : this.stopping.get();
         Thread thread = world == null ? null : world.aetheris$thread();
         if (thread == null || !thread.isAlive() || thread == Thread.currentThread()) {
            return;
         }

         if (stop) {
            this.crash(true);
            world.aetheris$stop();
         }

         long t0 = System.nanoTime();
         this.savesItself = world;
         boolean ended = this.await(world);
         if (!ended && !world.aetheris$saving()) {
            this.savesItself = null;
         }

         LOGGER.info(
            "The end of the game waited {} ms for the singleplayer world: {}", (System.nanoTime() - t0) / 1000000L, ended ? "saved" : "its server does not end"
         );
      } catch (Throwable var9) {
      }
   }

   public boolean hookMaySave(ExitSave.World world) {
      return world != this.savesItself;
   }

   private boolean await(ExitSave.World world) {
      if (world == null) {
         return true;
      } else {
         Thread thread = world.aetheris$thread();
         long start = System.nanoTime();
         long silent = world.aetheris$saving() ? 0L : Math.min(Math.max(0L, world.aetheris$silentMs()), this.quietMs - this.leastMs);
         long lastSign = start - silent * 1000000L;
         long chunks = chunksWritten;
         boolean saving = false;
         boolean interrupted = false;

         while (thread.isAlive()) {
            long now = System.nanoTime();
            if (chunks != chunksWritten || saving != world.aetheris$saving()) {
               chunks = chunksWritten;
               saving = world.aetheris$saving();
               lastSign = now;
            }

            if (now - lastSign >= this.quietMs * 1000000L || now - start >= this.mostMs * 1000000L) {
               break;
            }

            try {
               thread.join(20L);
            } catch (InterruptedException var16) {
               interrupted = true;
            }
         }

         if (interrupted) {
            Thread.currentThread().interrupt();
         }

         return !thread.isAlive();
      }
   }

   public interface World {
      Thread aetheris$thread();

      boolean aetheris$open();

      boolean aetheris$saving();

      long aetheris$silentMs();

      void aetheris$stop();
   }
}
