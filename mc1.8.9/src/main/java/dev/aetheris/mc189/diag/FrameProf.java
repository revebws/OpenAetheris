package dev.aetheris.mc189.diag;

import com.sun.management.ThreadMXBean;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.perf.PerfConfig;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.CompilationMXBean;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class FrameProf {
   public static final boolean ON = PerfConfig.bool("aetheris.diag.prof", false);
   private static final long SLOW_NS = Long.getLong("aetheris.diag.prof.slow", 0L) * 1000000L;
   private static final String AFFINITY = System.getProperty("aetheris.diag.affinity", "").trim();
   public static final boolean ACTIVE = ON || !AFFINITY.isEmpty();
   private static final int MAX_NODES = 1024;
   private static final int MAX_DEPTH = 64;
   private static final String[] names = new String[1024];
   private static final int[] parent = new int[1024];
   private static final int[] firstChild = new int[1024];
   private static final int[] nextSibling = new int[1024];
   private static final long[] ns = new long[1024];
   private static final long[] calls = new long[1024];
   private static int nodeCount;
   private static final long[] snap = new long[1024];
   private static long snapCycles;
   private static long snapGc;
   private static double cyclesPerNs;
   private static BufferedWriter slowCsv;
   private static int firstTop = -1;
   private static final int[] stackNode = new int[64];
   private static final long[] stackStart = new long[64];
   private static int depth;
   private static int rootsDone;
   private static long gapStart;
   private static long frameStart;
   private static long anomalies;
   private static Thread gameThread;
   private static Object gameProfiler;
   private static final int CPUS = 256;
   private static final int[] cpuHist = new int[256];
   private static int lastCpu = -1;
   private static int cpuChanges;
   private static int rowFrames;
   private static long rowStart;
   private static long rowCpuNs;
   private static long rowAlloc;
   private static long rowGcCount;
   private static long rowGcMs;
   private static long rowJitMs;
   private static BufferedWriter diagCsv;
   private static BufferedWriter profCsv;
   private static boolean failed;
   private static ThreadMXBean threads;
   private static CompilationMXBean jit;
   private static List<GarbageCollectorMXBean> gcs;

   private FrameProf() {
   }

   public static void frameStart(Object clientProfiler) {
      long now = System.nanoTime();
      if (gameThread == null) {
         init(clientProfiler);
      }

      if (ON && Thread.currentThread() == gameThread) {
         if (depth != 0) {
            anomalies++;
            depth = 0;
         }

         if (frameStart != 0L) {
            ns[0] = ns[0] + (now - frameStart);
            calls[0]++;
            ns[1 + Math.min(rootsDone, 2)] += now - gapStart;
            if (SLOW_NS > 0L && now - frameStart >= SLOW_NS && slowCsv != null) {
               writeSlow(now - frameStart);
               now = System.nanoTime();
            }
         }

         if (slowCsv != null) {
            System.arraycopy(ns, 0, snap, 0, nodeCount);
            snapCycles = ThreadCycles.now();
            snapGc = gcCount();
         }

         frameStart = now;
         gapStart = now;
         rootsDone = 0;
         rowFrames++;
         int cpu = NativeCpu.currentProcessor();
         if (cpu >= 0 && cpu < 256) {
            cpuHist[cpu]++;
            if (cpu != lastCpu && lastCpu >= 0) {
               cpuChanges++;
            }

            lastCpu = cpu;
         }

         if (now - rowStart >= 1000000000L && rowStart != 0L) {
            writeRow(now);
         } else if (rowStart == 0L) {
            startRow(now);
         }
      }
   }

   public static void vanillaStart(Object profiler, String name) {
      if (profiler == gameProfiler && Thread.currentThread() == gameThread) {
         push(name);
      }
   }

   public static void vanillaEnd(Object profiler) {
      if (profiler == gameProfiler && Thread.currentThread() == gameThread) {
         pop();
      }
   }

   public static void start(String name) {
      if (ON && Thread.currentThread() == gameThread) {
         push(name);
      }
   }

   public static void end() {
      if (ON && Thread.currentThread() == gameThread) {
         pop();
      }
   }

   private static void push(String name) {
      long now = System.nanoTime();
      int p;
      if (depth == 0) {
         ns[1 + Math.min(rootsDone, 2)] += now - gapStart;
         p = -1;
      } else {
         p = stackNode[depth - 1];
      }

      if (depth >= 64) {
         anomalies++;
      } else {
         stackNode[depth] = child(p, name);
         stackStart[depth] = now;
         depth++;
      }
   }

   private static void pop() {
      long now = System.nanoTime();
      if (depth == 0) {
         anomalies++;
      } else {
         depth--;
         int n = stackNode[depth];
         if (n >= 0) {
            ns[n] = ns[n] + (now - stackStart[depth]);
            calls[n]++;
         }

         if (depth == 0) {
            gapStart = now;
            if ("root".equals(names[n])) {
               rootsDone++;
            }
         }
      }
   }

   private static int child(int p, String name) {
      int c = p < 0 ? firstTop : firstChild[p];

      for (int i = c; i >= 0; i = nextSibling[i]) {
         if (names[i] == name) {
            return i;
         }
      }

      for (int ix = c; ix >= 0; ix = nextSibling[ix]) {
         if (names[ix].equals(name)) {
            return ix;
         }
      }

      return node(name, p);
   }

   private static int node(String name, int p) {
      if (nodeCount >= 1024) {
         anomalies++;
         return -1;
      } else {
         int n = nodeCount++;
         names[n] = name;
         parent[n] = p;
         firstChild[n] = -1;
         if (n >= 4) {
            if (p < 0) {
               nextSibling[n] = firstTop;
               firstTop = n;
            } else {
               nextSibling[n] = firstChild[p];
               firstChild[p] = n;
            }
         } else {
            nextSibling[n] = -1;
         }

         return n;
      }
   }

   private static String path(int n) {
      return parent[n] < 0 ? names[n] : path(parent[n]) + "/" + names[n];
   }

   private static void init(Object clientProfiler) {
      gameThread = Thread.currentThread();
      gameProfiler = clientProfiler;
      if (!AFFINITY.isEmpty()) {
         long mask = Long.parseUnsignedLong(AFFINITY.replaceFirst("^0[xX]", ""), 16);
         long old = NativeCpu.setThreadAffinity(mask);
         AetherisClient.LOGGER.info("[diag] game thread affinity 0x{} (previous 0x{})", Long.toHexString(mask), Long.toHexString(old));
      }

      if (ON) {
         String base = System.getProperty("aetheris.diag.out");
         if (base == null || base.trim().isEmpty()) {
            base = System.getProperty("aetheris.fpslog");
         }

         if (base == null || base.trim().isEmpty()) {
            base = "aetheris-diag";
         }

         threads = (ThreadMXBean)ManagementFactory.getThreadMXBean();
         jit = ManagementFactory.getCompilationMXBean();
         gcs = ManagementFactory.getGarbageCollectorMXBeans();

         try {
            Path p = Paths.get(base.trim()).toAbsolutePath();
            if (p.getParent() != null) {
               Files.createDirectories(p.getParent());
            }

            diagCsv = Files.newBufferedWriter(Paths.get(p + ".diag.csv"), StandardCharsets.UTF_8);
            diagCsv.write("unix_ms,dt_ms,frames,cpu_ms,alloc_bytes,gc_count,gc_ms,jit_ms,cpu_changes,top_cpu,top_cpu_frac,cpu_hist,anomalies,render_infos\n");
            profCsv = Files.newBufferedWriter(Paths.get(p + ".prof.csv"), StandardCharsets.UTF_8);
            profCsv.write("unix_ms,path,calls,ns\n");
            if (SLOW_NS > 0L) {
               cyclesPerNs = ThreadCycles.perNanosecond(10);
               slowCsv = Files.newBufferedWriter(Paths.get(p + ".slow.csv"), StandardCharsets.UTF_8);
               slowCsv.write("unix_ms,frame_ms,ran_ms,gcs,sections (path=ms)\n");
            }

            AetherisClient.LOGGER
               .info(
                  "[diag] frame profiler on: {}.diag.csv / .prof.csv, nanoTime {} ns, GetCurrentProcessorNumber {}",
                  p,
                  String.format(Locale.ROOT, "%.1f", nanoTimeCost()),
                  NativeCpu.available() ? "available" : "unavailable"
               );
         } catch (IOException var5) {
            failed = true;
            AetherisClient.LOGGER.error("[diag] cannot write the frame profile", var5);
         }
      }
   }

   private static double nanoTimeCost() {
      long sink = 0L;
      long t0 = System.nanoTime();

      for (int i = 0; i < 200000; i++) {
         sink += System.nanoTime();
      }

      long t1 = System.nanoTime();
      return sink == 42L ? -1.0 : (t1 - t0) / 200000.0;
   }

   private static long gcCount() {
      long count = 0L;

      for (GarbageCollectorMXBean gc : gcs) {
         count += Math.max(0L, gc.getCollectionCount());
      }

      return count;
   }

   private static void writeSlow(long frameNs) {
      long cycles = ThreadCycles.now();
      double ran = cycles >= 0L && snapCycles >= 0L && cyclesPerNs > 0.0 ? (cycles - snapCycles) / cyclesPerNs / 1000000.0 : -1.0;
      StringBuilder b = new StringBuilder(256);
      b.append(System.currentTimeMillis())
         .append(',')
         .append(String.format(Locale.ROOT, "%.3f,%.3f", frameNs / 1000000.0, ran))
         .append(',')
         .append(gcCount() - snapGc);

      for (int n = 1; n < nodeCount; n++) {
         long d = ns[n] - snap[n];
         if (d >= 200000L) {
            b.append(',').append(path(n)).append('=').append(String.format(Locale.ROOT, "%.2f", d / 1000000.0));
         }
      }

      try {
         slowCsv.write(b.append('\n').toString());
         slowCsv.flush();
      } catch (IOException var10) {
         slowCsv = null;
         AetherisClient.LOGGER.error("[diag] slow frame write failed, stopped", var10);
      }
   }

   private static void startRow(long now) {
      rowStart = now;
      rowCpuNs = threads.getCurrentThreadCpuTime();
      rowAlloc = threads.getCurrentThreadAllocatedBytes();
      long count = 0L;
      long ms = 0L;

      for (GarbageCollectorMXBean gc : gcs) {
         count += Math.max(0L, gc.getCollectionCount());
         ms += Math.max(0L, gc.getCollectionTime());
      }

      rowGcCount = count;
      rowGcMs = ms;
      rowJitMs = jit != null && jit.isCompilationTimeMonitoringSupported() ? jit.getTotalCompilationTime() : 0L;
      Arrays.fill(cpuHist, 0);
      cpuChanges = 0;
      rowFrames = 0;
   }

   private static void writeRow(long now) {
      long cpuNs = threads.getCurrentThreadCpuTime();
      long alloc = threads.getCurrentThreadAllocatedBytes();
      long count = 0L;
      long ms = 0L;

      for (GarbageCollectorMXBean gc : gcs) {
         count += Math.max(0L, gc.getCollectionCount());
         ms += Math.max(0L, gc.getCollectionTime());
      }

      long jitMs = jit != null && jit.isCompilationTimeMonitoringSupported() ? jit.getTotalCompilationTime() : 0L;
      if (!failed) {
         int top = 0;

         for (int i = 1; i < 256; i++) {
            if (cpuHist[i] > cpuHist[top]) {
               top = i;
            }
         }

         StringBuilder hist = new StringBuilder();

         for (int ix = 0; ix < 256; ix++) {
            if (cpuHist[ix] > 0) {
               hist.append(hist.length() == 0 ? "" : ";").append(ix).append(':').append(cpuHist[ix]);
            }
         }

         long unix = System.currentTimeMillis();
         int infos = Game.drawnSections(Minecraft.m_20213497());

         try {
            diagCsv.write(
               String.format(
                  Locale.ROOT,
                  "%d,%.3f,%d,%.3f,%d,%d,%d,%d,%d,%d,%.3f,%s,%d,%d%n",
                  unix,
                  (now - rowStart) / 1000000.0,
                  rowFrames,
                  (cpuNs - rowCpuNs) / 1000000.0,
                  alloc - rowAlloc,
                  count - rowGcCount,
                  ms - rowGcMs,
                  jitMs - rowJitMs,
                  cpuChanges,
                  top,
                  rowFrames > 0 ? (double)cpuHist[top] / rowFrames : 0.0,
                  hist,
                  anomalies,
                  infos
               )
            );
            diagCsv.flush();

            for (int n = 0; n < nodeCount; n++) {
               if (calls[n] > 0L || n < 4) {
                  profCsv.write(unix + "," + path(n) + "," + calls[n] + "," + ns[n] + "\n");
               }
            }

            profCsv.flush();
         } catch (IOException var18) {
            failed = true;
            AetherisClient.LOGGER.error("[diag] frame profile write failed, stopped", var18);
         }
      }

      startRow(now);
      rowCpuNs = threads.getCurrentThreadCpuTime();
      rowAlloc = threads.getCurrentThreadAllocatedBytes();
   }

   static {
      if (ON) {
         node("<frame>", -1);
         node("<gap0>", -1);
         node("<gap1>", -1);
         node("<gap2>", -1);
      }
   }
}
