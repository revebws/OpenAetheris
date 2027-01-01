package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.game.Game;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import net.minecraft.client.Minecraft;

public final class FramePriority {
   public static final boolean FRAME_ABOVE = "above".equals(System.getProperty("aetheris.threads.frame"));
   public static final boolean CHUNKS_BELOW = "below".equals(System.getProperty("aetheris.threads.chunks"));
   private static final String GAME = System.getProperty("aetheris.threads.game", "auto");
   private static final boolean GAME_ON = !FRAME_ABOVE && ("above".equals(GAME) || "auto".equals(GAME) && Runtime.getRuntime().availableProcessors() <= 2);
   private static final boolean GAME_OBSERVE = "observe".equals(GAME);
   private static final String WORKER = System.getProperty("aetheris.threads.worker", "auto");
   private static final boolean WORKER_BELOW = !FRAME_ABOVE
      && ("below".equals(WORKER) || "auto".equals(WORKER) && Runtime.getRuntime().availableProcessors() <= 2 && g1());
   private static final boolean WORKER_LOADING_NORMAL = WORKER_BELOW && !"below".equals(System.getProperty("aetheris.threads.worker.loading", "normal"));
   private static final int SETTLE_S = 45;
   private static final long SETTLE_NS = Math.max(0L, Long.getLong("aetheris.threads.game.settle", 45L)) * 1000000000L;
   private static final int SAMPLE_MS = 250;
   private static final int QUIET_SAMPLES = 8;
   private static final int QUIET_CHUNKS = 2;
   private static final int BUSY_CHUNKS = 16;
   private static final long SCAN_NS = 5000000000L;
   private static int gameAbove = -1;
   private static long nextScan;
   private static Object world;
   private static long worldT0;
   private static long nextSample;
   private static int quiet;
   private static int busy;
   private static int switches;
   private static ArcRenderer tuned;
   private static int workerSet;
   private static boolean loading = true;
   private static int loadQuiet;
   private static int loadBusy;
   private static int workerSwitches;

   private FramePriority() {
   }

   private static boolean g1() {
      for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) {
         if (b.getName().startsWith("G1 ")) {
            return true;
         }
      }

      return false;
   }

   public static void clientThread() {
      if (FRAME_ABOVE) {
         Thread.currentThread().setPriority(7);
         AetherisClient.LOGGER.info("[threads] client thread above normal");
      }
   }

   public static void game(Minecraft mc) {
      if (GAME_ON || GAME_OBSERVE || WORKER_LOADING_NORMAL) {
         long now = System.nanoTime();
         if (mc.f_26407825 != world) {
            world = mc.f_26407825;
            worldT0 = now;
            quiet = 0;
            busy = 0;
            switches = 0;
            loading = true;
            loadQuiet = 0;
            loadBusy = 0;
            if (gameAbove == 1) {
               set(0, "new world", now);
            }
         }

         if (now - nextSample >= 0L) {
            nextSample = now + 250000000L;
            int chunks = Game.waitingSections(mc);
            if (WORKER_LOADING_NORMAL) {
               sampleLoading(chunks);
            }

            if (GAME_ON || GAME_OBSERVE) {
               boolean settled = world != null && !mc.m_16222516() && now - worldT0 >= SETTLE_NS;
               if (!settled) {
                  quiet = 0;
                  if (gameAbove == 1) {
                     set(0, world == null ? "no world" : "integrated server", now);
                  }
               } else {
                  if (gameAbove != 1) {
                     quiet = chunks <= 2 ? quiet + 1 : 0;
                     if (quiet >= 8) {
                        quiet = 0;
                        set(1, "settled " + (now - worldT0) / 1000000L + " ms after the world loaded", now);
                     }
                  } else {
                     busy = chunks > 16 ? busy + 1 : 0;
                     if (busy >= 2) {
                        busy = 0;
                        set(0, chunks + " sections waiting", now);
                     } else if (GAME_ON && now - nextScan >= 0L) {
                        nextScan = now + 5000000000L;
                        helpers(9);
                     }
                  }
               }
            }
         }
      }
   }

   private static void set(int above, String why, long now) {
      gameAbove = above;
      nextScan = now + 5000000000L;
      int n = 0;
      if (GAME_ON) {
         Thread.currentThread().setPriority(above == 1 ? 7 : 5);
         n = helpers(above == 1 ? 9 : 5);
      }

      if (++switches <= 12) {
         AetherisClient.LOGGER
            .info(
               "[threads] {}game thread {}, {} network and sound threads {}: {}",
               GAME_ON ? "" : "(observe) ",
               above == 1 ? "above normal" : "normal",
               n,
               above == 1 ? "highest" : "normal",
               why
            );
      }
   }

   private static void sampleLoading(int chunks) {
      if (world == null) {
         loading = true;
         loadQuiet = 0;
         loadBusy = 0;
      } else if (loading) {
         loadQuiet = chunks <= 2 ? loadQuiet + 1 : 0;
         if (loadQuiet >= 8) {
            loading = false;
            loadQuiet = 0;
         }
      } else {
         loadBusy = chunks > 16 ? loadBusy + 1 : 0;
         if (loadBusy >= 2) {
            loading = true;
            loadBusy = 0;
         }
      }
   }

   private static int helpers(int priority) {
      ThreadGroup g = Thread.currentThread().getThreadGroup();

      while (g.getParent() != null) {
         g = g.getParent();
      }

      Thread[] all = new Thread[g.activeCount() + 16];
      int count = g.enumerate(all, true);
      int n = 0;

      for (int i = 0; i < count; i++) {
         Thread t = all[i];
         String name = t.getName();
         if (name.startsWith("Netty Client IO") || name.startsWith("Netty Epoll Client IO") || t.getClass().getName().startsWith("paulscode.sound.")) {
            n++;
            if (t.getPriority() != priority) {
               t.setPriority(priority);
            }
         }
      }

      return n;
   }

   static void apply(ArcRenderer r) {
      if ((FRAME_ABOVE || WORKER_BELOW) && r != null && TuneAb.KEY != 12) {
         boolean loadingNow = WORKER_LOADING_NORMAL && loading && world != null && !singleplayer();
         int want = FRAME_ABOVE ? 3 : (loadingNow ? 2 : 1);
         if (r != tuned || want != workerSet) {
            boolean first = r != tuned;
            tuned = r;
            workerSet = want;
            boolean ok = r.tune(12, want);
            if (first || ++workerSwitches <= 12) {
               AetherisClient.LOGGER
                  .info(
                     "[threads] render worker {}: {}{}",
                     want == 3 ? "above normal" : (want == 2 ? "normal" : "below normal"),
                     ok ? "set" : "not available",
                     want == 2 ? " (world loading)" : ""
                  );
            }
         }
      }
   }

   private static boolean singleplayer() {
      Minecraft mc = Minecraft.m_20213497();
      return mc != null && mc.m_16222516();
   }

   public static void chunkWorker() {
      if (CHUNKS_BELOW) {
         Thread.currentThread().setPriority(4);
      }
   }
}
