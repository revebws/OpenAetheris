package dev.aetheris.mc1710.perf.present;

import java.util.Arrays;
import java.util.Locale;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GLContext;

final class PresentGpuTimes {
   static final boolean ENABLED = Boolean.getBoolean("aetheris.diag.presentGpu");
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final int RING = 512;
   private static final int[] queries = new int[512];
   private static final int[] kinds = new int[512];
   private static final long[] cpu = new long[512];
   private static int head;
   private static int tail;
   private static boolean ready;
   private static boolean failed;
   private static long lastGpuEnd = -1L;
   private static long lastCpuEnd = -1L;
   private static boolean lastPresented;
   private static long lastFrameEndGpu = -1L;
   private static final int SAMPLES = 65536;
   private static final long[] gpuAfter = new long[65536];
   private static final long[] gpuOther = new long[65536];
   private static final long[] cpuAfter = new long[65536];
   private static final long[] cpuOther = new long[65536];
   private static int nAfter;
   private static int nOther;
   private static long swapSum;
   private static int swapCount;
   private static long windowStart;

   private PresentGpuTimes() {
   }

   static void frameEnd(boolean presented, long cpuNanos) {
      if (init()) {
         issue(presented ? 1 : 0, cpuNanos);
      }
   }

   static void afterSwap() {
      if (ready && !failed) {
         issue(2, System.nanoTime());
      }
   }

   private static boolean init() {
      if (failed) {
         return false;
      } else {
         if (!ready) {
            if (!GLContext.getCapabilities().OpenGL33) {
               failed = true;
               LOGGER.warn("[presentgpu] GL 3.3 timer queries unavailable");
               return false;
            }

            for (int i = 0; i < 512; i++) {
               queries[i] = GL15.glGenQueries();
            }

            ready = true;
            windowStart = System.nanoTime();
            LOGGER.info("[presentgpu] on");
         }

         return true;
      }
   }

   private static void issue(int kind, long cpuNanos) {
      if (head - tail >= 512) {
         collect(true);
      }

      int slot = head & 511;
      GL33.glQueryCounter(queries[slot], 36392);
      kinds[slot] = kind;
      cpu[slot] = cpuNanos;
      head++;
      collect(false);
   }

   private static void collect(boolean force) {
      while (tail < head) {
         int slot = tail & 511;
         if (force || GL15.glGetQueryObjecti(queries[slot], 34919) != 0) {
            long t = GL33.glGetQueryObjectui64(queries[slot], 34918);
            force = false;
            tail++;
            take(kinds[slot], t, cpu[slot]);
            continue;
         }
         break;
      }

      long now = System.nanoTime();
      if (now - windowStart >= 10000000000L) {
         report();
         windowStart = now;
      }
   }

   private static void take(int kind, long gpu, long cpuNanos) {
      if (kind == 2) {
         if (lastFrameEndGpu >= 0L) {
            swapSum = swapSum + (gpu - lastFrameEndGpu);
            swapCount++;
         }
      } else {
         if (lastGpuEnd >= 0L) {
            long g = gpu - lastGpuEnd;
            long c = cpuNanos - lastCpuEnd;
            if (lastPresented) {
               if (nAfter < 65536) {
                  gpuAfter[nAfter] = g;
                  cpuAfter[nAfter++] = c;
               }
            } else if (nOther < 65536) {
               gpuOther[nOther] = g;
               cpuOther[nOther++] = c;
            }
         }

         lastGpuEnd = gpu;
         lastCpuEnd = cpuNanos;
         lastPresented = kind == 1;
         lastFrameEndGpu = gpu;
      }
   }

   private static void report() {
      LOGGER.info(
         String.format(
            Locale.ROOT,
            "[presentgpu] after a present: %d frames, gpu %s, cpu %s | others: %d frames, gpu %s, cpu %s | swap on gpu mean %.1f us (%d)",
            nAfter,
            stats(gpuAfter, nAfter),
            stats(cpuAfter, nAfter),
            nOther,
            stats(gpuOther, nOther),
            stats(cpuOther, nOther),
            swapCount > 0 ? swapSum / 1000.0 / swapCount : -1.0,
            swapCount
         )
      );
      nAfter = 0;
      nOther = 0;
      swapSum = 0L;
      swapCount = 0;
   }

   private static String stats(long[] v, int n) {
      if (n == 0) {
         return "-";
      } else {
         long[] s = Arrays.copyOf(v, n);
         Arrays.sort(s);
         long sum = 0L;

         for (int i = 0; i < n; i++) {
            sum += s[i];
         }

         return String.format(
            Locale.ROOT,
            "mean %.1f p50 %.1f p90 %.1f p99 %.1f us",
            sum / 1000.0 / n,
            s[n / 2] / 1000.0,
            s[(int)(n * 0.9)] / 1000.0,
            s[Math.min(n - 1, (int)(n * 0.99))] / 1000.0
         );
      }
   }
}
