package dev.aetheris.mc189.diag;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_92766678;
import net.minecraft.unmapped.C_32594356.C_55814880;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LightCost {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.lightCost");
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   public static final int NEAR = 0;
   public static final int QUEUE = 1;
   private static final String[] JOBS = new String[]{"block near a player", "relight queue"};
   private static final String[] TYPES = new String[]{"sky", "block"};
   private static final int WINDOW = 400;
   private static final long LONG = 2000000L;
   private static final long[][] BY_JOB = new long[JOBS.length][4];
   private static final long[][][] BY_TYPE = new long[JOBS.length][TYPES.length][11];
   private static int ticks;
   private static C_64041439 world;
   private static int job;
   private static C_14917579 queued;
   private static long jobStart;
   private static long inJob;
   private static int jobSearches;
   private static int jobVisited;
   private static int jobDifferent;
   private static boolean searching;
   private static int x;
   private static int y;
   private static int z;
   private static int type;
   private static int stored;
   private static long start;
   private static int removed;
   private static int spread;
   private static final byte[] HAD = new byte[262144];
   private static final int[] WRITTEN = new int[262144];
   private static int written;
   private static final long[] MARKED = new long[2];
   private static final long[] NEEDED = new long[2];
   private static final Map<C_14917579, Long> ARRIVED = new WeakHashMap<>();

   private LightCost() {
   }

   public static void filled(C_14917579 chunk) {
      ARRIVED.put(chunk, System.nanoTime());
   }

   public static void jobStart(int which, C_64041439 w, C_14917579 chunk) {
      if (which == 0 && ++ticks > 400) {
         report();
         ticks = 1;
      }

      world = w;
      job = which;
      queued = chunk;
      inJob = 0L;
      jobDifferent = 0;
      jobVisited = 0;
      jobSearches = 0;
      jobStart = System.nanoTime();
   }

   public static void jobEnd() {
      if (world != null) {
         long ns = System.nanoTime() - jobStart - inJob;
         long[] s = BY_JOB[job];
         s[0]++;
         s[1] += ns;
         if (ns >= 2000000L) {
            s[2]++;
            s[3] += ns;
            if (job == 1) {
               LOGGER.info(
                  String.format(
                     Locale.ROOT,
                     "[light] relight queue of chunk %d %d: %.2f ms, %d searches, %d blocks visited, %d values different, %s",
                     queued.f_61945954,
                     queued.f_46577147,
                     ns / 1000000.0,
                     jobSearches,
                     jobVisited,
                     jobDifferent,
                     around(world, (queued.f_61945954 << 4) + 8, (queued.f_46577147 << 4) + 8)
                  )
               );
            }
         }

         world = null;
         queued = null;
      }
   }

   public static void searchStart(C_64041439 w, C_92766678 t, C_32594356 pos) {
      if (w == world) {
         long t0 = System.nanoTime();
         x = pos.m_32364273();
         y = pos.m_62825721();
         z = pos.m_23514936();
         type = t == C_92766678.f_02629467 ? 0 : 1;
         stored = w.m_15475075(t, pos);
         written = 0;
         spread = 0;
         removed = 0;
         searching = true;
         start = System.nanoTime();
         inJob = inJob + (start - t0);
      }
   }

   public static void visitToRemove(C_64041439 w) {
      if (searching && w == world) {
         removed++;
      }
   }

   public static void visitToSpread(C_64041439 w) {
      if (searching && w == world) {
         spread++;
      }
   }

   public static void write(C_64041439 w, C_92766678 t, C_32594356 pos) {
      if (searching && w == world) {
         int at = pos.m_32364273() - x + 32 | pos.m_62825721() - y + 32 << 6 | pos.m_23514936() - z + 32 << 12;
         if (HAD[at] == 0) {
            HAD[at] = (byte)(w.m_15475075(t, pos) + 1);
            WRITTEN[written++] = at;
         }
      }
   }

   public static void searchEnd(C_64041439 w, C_92766678 t, boolean loaded) {
      if (searching && w == world) {
         long end = System.nanoTime();
         long ns = end - start;
         searching = false;
         int different = 0;
         C_55814880 p = new C_55814880();

         for (int i = 0; i < written; i++) {
            int at = WRITTEN[i];
            p.m_53471696((at & 63) - 32 + x, (at >> 6 & 63) - 32 + y, (at >> 12 & 63) - 32 + z);
            mark(MARKED, p.m_32364273(), p.m_62825721(), p.m_23514936());
            if (w.m_15475075(t, p) != HAD[at] - 1) {
               different++;
               mark(NEEDED, p.m_32364273(), p.m_62825721(), p.m_23514936());
            }

            HAD[at] = 0;
         }

         int marked = Long.bitCount(MARKED[0]) + Long.bitCount(MARKED[1]);
         int needed = Long.bitCount(NEEDED[0]) + Long.bitCount(NEEDED[1]);
         MARKED[0] = MARKED[1] = NEEDED[0] = NEEDED[1] = 0L;
         int visited = removed + spread;
         jobSearches++;
         jobVisited += visited;
         jobDifferent += different;
         long[] s = BY_TYPE[job][type];
         s[0]++;
         s[1] += loaded ? 0L : 1L;
         s[2] += loaded && visited == 0 ? 1L : 0L;
         s[3] += visited;
         s[4] += different;
         s[5] += ns;
         s[9] += marked;
         s[10] += needed;
         if (ns >= 2000000L) {
            s[6]++;
            s[7] += ns;
            s[8] += different == 0 ? 1L : 0L;
            LOGGER.info(
               String.format(
                  Locale.ROOT,
                  "[light] %s, %s light at y %d: %.2f ms, value %d -> %d, visited %d to take away and %d to spread, wrote %d positions, %d different in the end, %d sections marked (%d for the different ones), %s",
                  JOBS[job],
                  TYPES[type],
                  y,
                  ns / 1000000.0,
                  stored,
                  w.m_15475075(t, p.m_53471696(x, y, z)),
                  removed,
                  spread,
                  written,
                  different,
                  marked,
                  needed,
                  around(w, x, z)
               )
            );
         }

         inJob = inJob + (System.nanoTime() - end);
      }
   }

   private static void mark(long[] bits, int px, int py, int pz) {
      for (int sx = px - 1 >> 4; sx <= px + 1 >> 4; sx++) {
         for (int sy = Math.max(0, py - 1 >> 4); sy <= Math.min(15, py + 1 >> 4); sy++) {
            for (int sz = pz - 1 >> 4; sz <= pz + 1 >> 4; sz++) {
               int at = (sx - (x >> 4) + 2) * 25 + (sy - (y >> 4) + 2) * 5 + sz - (z >> 4) + 2;
               bits[at >> 6] = bits[at >> 6] | 1L << (at & 63);
            }
         }
      }
   }

   private static String around(C_64041439 w, int bx, int bz) {
      long youngest = Long.MAX_VALUE;
      int missing = 0;
      long now = System.nanoTime();

      for (int dx = -1; dx <= 1; dx++) {
         for (int dz = -1; dz <= 1; dz++) {
            C_14917579 c = w.m_27928573((bx >> 4) + dx, (bz >> 4) + dz);
            if (c.getClass() != C_14917579.class) {
               missing++;
            } else {
               Long at = ARRIVED.get(c);
               youngest = at == null ? youngest : Math.min(youngest, now - at);
            }
         }
      }

      return (youngest == Long.MAX_VALUE ? "no chunk around came by packet" : String.format(Locale.ROOT, "youngest chunk around %.1f s old", youngest / 1.0E9))
         + ", "
         + missing
         + " of 9 missing";
   }

   public static long[] testCounts(int which) {
      long[] out = new long[5];

      for (long[] v : BY_TYPE[which]) {
         out[0] += v[0];
         out[1] += v[3];
         out[2] += v[4];
         out[3] += v[9];
         out[4] += v[10];
      }

      return out;
   }

   private static void report() {
      for (int j = 0; j < JOBS.length; j++) {
         long[] s = BY_JOB[j];
         LOGGER.info(
            String.format(
               Locale.ROOT,
               "[light] sums of %d ticks, %s: %d calls, %.2f ms; %d over 2 ms with %.2f ms",
               400,
               JOBS[j],
               s[0],
               s[1] / 1000000.0,
               s[2],
               s[3] / 1000000.0
            )
         );
         Arrays.fill(s, 0L);

         for (int t = 0; t < TYPES.length; t++) {
            long[] v = BY_TYPE[j][t];
            if (v[0] > 0L) {
               LOGGER.info(
                  String.format(
                     Locale.ROOT,
                     "[light]   %s: %d searches, %d without loaded surroundings, %d with the right value already, %d blocks visited, %d values different, %.2f ms; %d over 2 ms with %.2f ms, %d of them changed nothing; %d sections marked, %d for the different ones",
                     TYPES[t],
                     v[0],
                     v[1],
                     v[2],
                     v[3],
                     v[4],
                     v[5] / 1000000.0,
                     v[6],
                     v[7] / 1000000.0,
                     v[8],
                     v[9],
                     v[10]
                  )
               );
            }

            Arrays.fill(v, 0L);
         }
      }
   }
}
