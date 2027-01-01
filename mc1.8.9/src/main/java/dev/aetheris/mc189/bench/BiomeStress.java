package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.world.IntPools;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_28112798;
import net.minecraft.unmapped.C_29144146;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_44627882;
import net.minecraft.unmapped.C_61837504;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_70668269;
import net.minecraft.unmapped.C_84173844;
import net.minecraft.unmapped.C_97313606;

public final class BiomeStress {
   public static final boolean UNLOCKED = Boolean.getBoolean("aetheris.diag.biomeCacheUnlocked");
   private static final int THREADS = Integer.getInteger("aetheris.diag.biomeStress", 0);
   private static final int GENLAYER_SECONDS = Integer.getInteger("aetheris.diag.genLayerStress", 0);
   private static final boolean CHECK = Boolean.getBoolean("aetheris.diag.biomeCheck");
   public static final boolean COUNT = THREADS > 0 || GENLAYER_SECONDS > 0 || CHECK || Boolean.getBoolean("aetheris.diag.biomeCacheCount");
   public static final boolean ON = COUNT || UNLOCKED;
   private static final int SECONDS = Integer.getInteger("aetheris.diag.biomeStress.seconds", 10);
   private static final int MISSES = Integer.getInteger("aetheris.diag.biomeStress.misses", 500);
   private static final int AREAS = 32;
   private static final AtomicInteger INSIDE = new AtomicInteger();
   private static final AtomicLong CALLS = new AtomicLong();
   private static final AtomicLong CLIENT_CALLS = new AtomicLong();
   private static final AtomicLong OVERLAPS = new AtomicLong();
   private static final AtomicLong MISSES_SEEN = new AtomicLong();
   private static final AtomicLong MISS_OVERLAPS = new AtomicLong();
   private static final AtomicInteger MAX_INSIDE = new AtomicInteger();
   private static C_64041439 lastWorld;
   private static int worlds;
   private static long lastLog;
   private static long loggedCalls;
   private static boolean stressed;
   private static long lastCheck;
   private static final Set<Long> CHECKED = new HashSet<>();
   private static long checkedWrong;

   private BiomeStress() {
   }

   private static boolean clientWorld(C_28112798 wcm) {
      C_64041439 w = Minecraft.m_20213497().f_26407825;
      return w != null && w.f_00524883.m_40954949() == wcm;
   }

   public static boolean enter(C_28112798 wcm) {
      if (!clientWorld(wcm)) {
         return false;
      } else {
         int n = INSIDE.incrementAndGet();
         CALLS.incrementAndGet();
         if (Minecraft.m_20213497().m_33616981()) {
            CLIENT_CALLS.incrementAndGet();
         }

         if (n > 1) {
            OVERLAPS.incrementAndGet();
         }

         MAX_INSIDE.accumulateAndGet(n, Math::max);
         return true;
      }
   }

   public static void exit() {
      INSIDE.decrementAndGet();
   }

   public static void miss(C_28112798 wcm) {
      if (clientWorld(wcm)) {
         MISSES_SEEN.incrementAndGet();
         if (INSIDE.get() > 1) {
            MISS_OVERLAPS.incrementAndGet();
         }
      }
   }

   public static void tick(Minecraft mc) {
      C_64041439 world = mc.f_26407825;
      long now = System.currentTimeMillis();
      if (world != lastWorld) {
         log("world change");
         lastWorld = world;
         if (world != null) {
            worlds++;
         }
      } else if (now - lastLog >= 10000L && CALLS.get() != loggedCalls) {
         log("10 s");
      }

      if (CHECK && world != null && mc.m_37046522() != null && now - lastCheck >= 10000L) {
         lastCheck = now;
         check(mc.m_37046522());
      }

      if (world != null && mc.f_28396371 != null && !stressed) {
         stressed = true;
         if (THREADS > 0) {
            startCacheStress();
         }

         if (GENLAYER_SECONDS > 0) {
            startGenLayerStress(mc.m_37046522());
         }
      }
   }

   private static void check(C_29144146 server) {
      server.m_78135006(
         () -> {
            C_70668269 ws = server.m_54705229(0);
            if (ws != null) {
               C_28112798 fresh = new C_28112798(ws.m_92966154(), ws.m_67440400().m_80583926(), ws.m_67440400().m_69294490());
               int added = 0;
               int wrong = 0;

               for (C_14917579 c : new ArrayList<>(ws.f_55499904.m_00955784())) {
                  if (CHECKED.add(C_97313606.m_72770831(c.f_61945954, c.f_46577147))) {
                     added++;
                     C_28105876[] b = fresh.m_48531732(null, c.f_61945954 * 16, c.f_46577147 * 16, 16, 16, false);
                     byte[] a = c.m_17523919();

                     for (int i = 0; i < b.length; i++) {
                        if ((b[i].f_37435859 & 0xFF) != (a[i] & 255)) {
                           wrong++;
                           break;
                        }
                     }
                  }
               }

               checkedWrong += wrong;
               if (added > 0) {
                  AetherisClient.LOGGER
                     .info(
                        "[biomestress] RESULT check ({}): chunks {}, with other biomes {}; so far {}, {}",
                        IntPools.SHARED ? "shared pools" : "pools per thread",
                        added,
                        wrong,
                        CHECKED.size(),
                        checkedWrong
                     );
               }
            }
         }
      );
   }

   private static void log(String why) {
      lastLog = System.currentTimeMillis();
      loggedCalls = CALLS.get();
      AetherisClient.LOGGER
         .info(
            "[biomecache] {} (world {}): calls {} (client thread {}), with another thread inside {}, misses {}, with another thread inside {}, most threads inside {}",
            why,
            worlds,
            CALLS.get(),
            CLIENT_CALLS.get(),
            OVERLAPS.get(),
            MISSES_SEEN.get(),
            MISS_OVERLAPS.get(),
            MAX_INSIDE.get()
         );
   }

   private static void startCacheStress() {
      AtomicReference<C_28112798> current = new AtomicReference<>();
      CyclicBarrier barrier = new CyclicBarrier(THREADS, () -> current.set(new C_84173844(C_28105876.f_81101322, 0.5F)));
      AtomicLong calls = new AtomicLong();
      AtomicLong errors = new AtomicLong();
      AtomicLong rounds = new AtomicLong();
      AtomicLong badRounds = new AtomicLong();
      List<String> firstErrors = new ArrayList<>();
      List<Thread> threads = new ArrayList<>();
      long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(SECONDS);
      AetherisClient.LOGGER
         .info("[biomestress] cache: {} threads, {} misses each per round, {} s, {}", THREADS, MISSES, SECONDS, UNLOCKED ? "without the lock" : "with the lock");

      for (int t = 0; t < THREADS; t++) {
         int row = t;
         Thread th = new Thread(() -> {
            while (System.nanoTime() < end) {
               try {
                  if (barrier.await(5L, TimeUnit.SECONDS) == 0) {
                     rounds.incrementAndGet();
                  }
               } catch (Exception var20) {
                  return;
               }

               C_28112798 wcm = current.get();
               boolean bad = false;

               for (int i = 0; i < MISSES; i++) {
                  C_32594356 pos = new C_32594356(i * 16 + 8, 64, row * 16 + 8);

                  try {
                     wcm.m_50389818(pos, C_28105876.f_63466745);
                     calls.incrementAndGet();
                  } catch (Throwable var19) {
                     Throwable e = var19;
                     errors.incrementAndGet();
                     bad = true;
                     synchronized (firstErrors) {
                        if (firstErrors.size() < 3) {
                           StackTraceElement[] st = e.getStackTrace();
                           firstErrors.add(e + " at " + (st.length > 0 ? st[0] : "?") + (st.length > 2 ? " < " + st[1] + " < " + st[2] : ""));
                        }
                     }
                  }
               }

               if (bad) {
                  badRounds.incrementAndGet();
               }
            }
         }, "Aetheris biome stress " + t);
         th.setDaemon(true);
         threads.add(th);
      }

      Thread report = new Thread(
         () -> {
            long t0 = System.nanoTime();
            threads.forEach(Thread::start);

            for (Thread thx : threads) {
               try {
                  thx.join(TimeUnit.SECONDS.toMillis(SECONDS) + 30000L);
               } catch (InterruptedException var11x) {
                  Thread.currentThread().interrupt();
               }
            }

            long alive = threads.stream().filter(Thread::isAlive).count();
            AetherisClient.LOGGER
               .info(
                  "[biomestress] RESULT cache {}: threads {}, rounds {}, calls {}, errors {}, rounds with errors (per thread) {}, still running {}, {} ms{}",
                  UNLOCKED ? "unlocked" : "locked",
                  THREADS,
                  rounds.get(),
                  calls.get(),
                  errors.get(),
                  badRounds.get(),
                  alive,
                  (System.nanoTime() - t0) / 1000000L,
                  firstErrors.isEmpty() ? "" : ", first: " + firstErrors
               );
         },
         "Aetheris biome stress report"
      );
      report.setDaemon(true);
      report.start();
   }

   private static void startGenLayerStress(C_29144146 server) {
      if (server == null) {
         AetherisClient.LOGGER.info("[biomestress] genlayer: no integrated server, skipped");
      } else {
         Thread driver = new Thread(() -> runGenLayerStress(server), "Aetheris genlayer stress");
         driver.setDaemon(true);
         driver.start();
      }
   }

   private static int[] layerIds(C_28112798 wcm, int area) {
      int c = 30000 + area * 64;
      C_28105876[] b = wcm.m_48531732(null, c * 16, -c * 16, 16, 16, false);
      int[] ids = new int[b.length];

      for (int i = 0; i < b.length; i++) {
         ids[i] = b[i] == null ? -1 : b[i].f_37435859;
      }

      return ids;
   }

   private static void runGenLayerStress(C_29144146 server) {
      String mode = IntPools.SHARED ? "shared pools" : "pools per thread";
      C_28112798 wcm = new C_28112798(0L, C_61837504.f_99408143, "");
      int[][] ref = new int[32][];
      int unsettled = 0;

      for (int a = 0; a < 32; a++) {
         int[] x = layerIds(wcm, a);
         int[] y = layerIds(wcm, a);
         int[] z = layerIds(wcm, a);
         ref[a] = !Arrays.equals(x, y) && !Arrays.equals(x, z) ? y : x;
         if (!Arrays.equals(x, y) || !Arrays.equals(y, z)) {
            unsettled++;
         }
      }

      int unsettledAreas = unsettled;
      C_70668269 ws = server.m_54705229(0);
      long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(GENLAYER_SECONDS);
      List<int[]> generated = new ArrayList<>();
      AtomicInteger next = new AtomicInteger();
      C_44627882[] gen = new C_44627882[1];
      Thread client = new Thread(
         () -> {
            long runs = 0L;
            long bad = 0L;

            while (System.nanoTime() < end) {
               for (int ax = 0; ax < 32; ax++) {
                  runs++;
                  if (!Arrays.equals(layerIds(wcm, ax), ref[ax])) {
                     bad++;
                  }
               }
            }

            AetherisClient.LOGGER
               .info(
                  "[biomestress] RESULT genlayer client ({}): runs {}, differing runs {}, reference areas that differed while taken {}",
                  mode,
                  runs,
                  bad,
                  unsettledAreas
               );
         },
         "Aetheris genlayer stress client"
      );
      client.setDaemon(true);
      client.start();
      long tasks = 0L;

      try {
         while (System.nanoTime() < end) {
            server.m_78135006(() -> {
               if (gen[0] == null) {
                  gen[0] = ws.f_00524883.m_68241328();
               }

               for (int k = 0; k < 8; k++) {
                  int n = next.getAndIncrement();
                  int cx = 40000 + n % 512;
                  int cz = 40000 + n / 512;
                  C_14917579 c = gen[0].m_63148559(cx, cz);
                  byte[] b = c.m_17523919();
                  int[] rec = new int[2 + b.length];
                  rec[0] = cx;
                  rec[1] = cz;

                  for (int i = 0; i < b.length; i++) {
                     rec[2 + i] = b[i] & 255;
                  }

                  generated.add(rec);
               }
            }).get(30L, TimeUnit.SECONDS);
            tasks++;
         }

         client.join(60000L);
         Integer result = server.<Integer>m_53692083(() -> {
            C_28112798 fresh = new C_28112798(ws.m_92966154(), ws.m_67440400().m_80583926(), ws.m_67440400().m_69294490());
            int bad = 0;

            for (int[] rec : generated) {
               C_28105876[] b = fresh.m_48531732(null, rec[0] * 16, rec[1] * 16, 16, 16, false);

               for (int i = 0; i < b.length; i++) {
                  if ((b[i].f_37435859 & 0xFF) != rec[2 + i]) {
                     bad++;
                     break;
                  }
               }
            }

            return bad;
         }).get(60L, TimeUnit.SECONDS);
         AetherisClient.LOGGER
            .info("[biomestress] RESULT genlayer server ({}): chunks {}, differing chunks {}, tasks {}", mode, generated.size(), result, tasks);
      } catch (Exception var16) {
         AetherisClient.LOGGER.warn("[biomestress] genlayer stopped", var16);
      }
   }
}
