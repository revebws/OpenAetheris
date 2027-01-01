package dev.aetheris.mc189.arc;

import com.sun.management.ThreadMXBean;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.diag.ThreadCycles;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

public final class JoinTrace {
   private static final boolean NATIVE_READ = Boolean.getBoolean("aetheris.diag.join.native");
   private static final boolean EVERY_WORLD = Boolean.getBoolean("aetheris.diag.join.everyWorld");
   private static final String[] NATIVE = new String[]{
      "nat_submit_ns",
      "nat_end_ns",
      "nat_acquire_ns",
      "nat_ring_wait_ns",
      "nat_entity_ns",
      "nat_tex_ns",
      "nat_tex_bytes",
      "nat_commit_ns",
      "nat_commits",
      "nat_models",
      "nat_present_ns",
      "nat_present_wait_ns",
      "nat_gpu_frame_ns",
      "nat_worker_wakes",
      "nat_worker_wake_ns",
      "nat_arena_bytes",
      "nat_model_bytes"
   };
   private static final int GAUGES = 2;
   private static final long WINDOW_NS = (long)(Double.parseDouble(System.getProperty("aetheris.diag.join.seconds", "5")) * 1.0E9);
   private static final long MIN_NS = (long)(Double.parseDouble(System.getProperty("aetheris.diag.join.minMs", "5")) * 1000000.0);
   private static final long[] nat = new long[NATIVE.length];
   private static final long[] natNow = new long[NATIVE.length];
   private static final int N = JoinTrace.Phase.values().length;
   private static final int STRIDE = 7 + 2 * N + NATIVE.length;
   private static final ThreadMXBean THREADS = ManagementFactory.getPlatformMXBean(ThreadMXBean.class);
   private static final long[] DATA = new long[STRIDE * 1024];
   private static final long[] starts = new long[N];
   private static final int[] depth = new int[N];
   private static final long[] totals = new long[2 * N];
   private static Thread client;
   private static long frame;
   private static long start;
   private static long uploads;
   private static long uploadTime;
   private static long bytes;
   private static long allocated;
   private static long runCycles;
   private static int used;
   private static boolean active;

   private JoinTrace() {
   }

   public static void start() {
      if (client == null || EVERY_WORLD) {
         client = Thread.currentThread();
         used = 0;
         active = true;
         start = System.nanoTime();
         nextFrame(start);
         if (EVERY_WORLD) {
            AetherisClient.LOGGER.info("[join] trace window starts at this world load");
         }
      }
   }

   public static void begin(JoinTrace.Phase phase) {
      if (Thread.currentThread() == client && active) {
         int i = phase.ordinal();
         totals[2 * i + 1]++;
         if (depth[i]++ == 0) {
            starts[i] = System.nanoTime();
         }
      }
   }

   public static void end(JoinTrace.Phase phase) {
      if (Thread.currentThread() == client && active) {
         int i = phase.ordinal();
         if (depth[i] > 0 && --depth[i] == 0) {
            totals[2 * i] = totals[2 * i] + (System.nanoTime() - starts[i]);
         }
      }
   }

   public static void loop() {
      if (active) {
         long now = System.nanoTime();
         long dt = now - frame;
         if (dt >= MIN_NS && used < DATA.length) {
            DATA[used++] = frame - start;
            DATA[used++] = dt;
            DATA[used++] = TextureMirror.uploadNs - uploadTime;
            DATA[used++] = TextureMirror.uploads - uploads;
            DATA[used++] = TextureMirror.uploadBytes - bytes;
            long current = allocation();
            DATA[used++] = allocated >= 0L && current >= allocated ? current - allocated : -1L;
            long cycles = ThreadCycles.now();
            DATA[used++] = runCycles >= 0L && cycles >= runCycles ? cycles - runCycles : -1L;

            for (int i = 0; i < N; i++) {
               DATA[used++] = depth[i] != 0 ? -1L : totals[2 * i];
               DATA[used++] = totals[2 * i + 1];
            }

            boolean got = readNative(natNow);

            for (int i = 0; i < NATIVE.length; i++) {
               if (!got) {
                  DATA[used++] = -1L;
               } else if (i >= NATIVE.length - 2) {
                  DATA[used++] = natNow[i];
               } else {
                  DATA[used++] = natNow[i] >= nat[i] ? natNow[i] - nat[i] : -1L;
               }
            }
         }

         if (now - start >= WINDOW_NS) {
            active = false;
            write();
         } else {
            nextFrame(now);
         }
      }
   }

   private static void nextFrame(long now) {
      frame = now;
      allocated = allocation();
      runCycles = ThreadCycles.now();
      uploadTime = TextureMirror.uploadNs;
      uploads = TextureMirror.uploads;
      bytes = TextureMirror.uploadBytes;
      readNative(nat);
      Arrays.fill(depth, 0);
      Arrays.fill(totals, 0L);
   }

   private static boolean readNative(long[] out) {
      if (!NATIVE_READ) {
         return false;
      } else {
         ArcStats s;
         try {
            s = ArcFrame.traceStats();
         } catch (RuntimeException var3) {
            s = null;
         }

         if (s == null) {
            return false;
         } else {
            long[] v = new long[]{
               s.cpuSubmitNs,
               s.cpuEndNs,
               s.cpuAcquireNs,
               s.ringWaitNs,
               s.entityCpuNs,
               s.texCpuNs,
               s.texUploadBytes,
               s.meshCommitNs,
               s.meshCommits,
               s.modelCreates,
               s.presentNs,
               s.presentWaitNs,
               s.gpuFrameNs,
               s.workerWakes,
               s.workerWakeNs,
               s.arenaCapacityBytes,
               s.modelBytes
            };
            System.arraycopy(v, 0, out, 0, v.length);
            return true;
         }
      }
   }

   private static long allocation() {
      return THREADS != null && THREADS.isThreadAllocatedMemorySupported() && THREADS.isThreadAllocatedMemoryEnabled()
         ? THREADS.getCurrentThreadAllocatedBytes()
         : -1L;
   }

   private static void write() {
      double perNs = ThreadCycles.perNanosecond(10);

      for (int i = 6; i < used; i += STRIDE) {
         DATA[i] = DATA[i] >= 0L && !(perNs <= 0.0) ? Math.round(DATA[i] / perNs) : -1L;
      }

      try (BufferedWriter out = Files.newBufferedWriter(Path.of(System.getProperty("aetheris.diag.join")))) {
         out.write("start_ns,frame_ns,upload_ns,uploads,bytes,allocated_bytes,run_ns");

         for (JoinTrace.Phase p : JoinTrace.Phase.values()) {
            out.write("," + p + "_ns," + p + "_calls");
         }

         for (String n : NATIVE) {
            out.write("," + n);
         }

         out.newLine();

         for (int i = 0; i < used; i += STRIDE) {
            out.write(Long.toString(DATA[i]));

            for (int j = 1; j < STRIDE; j++) {
               out.write("," + DATA[i + j]);
            }

            out.newLine();
         }
      } catch (RuntimeException | IOException var9) {
         AetherisClient.LOGGER.warn("Cannot write join timings", var9);
      }
   }

   public static final class Config {
      public static final boolean ON = !System.getProperty("aetheris.diag.join", "").isEmpty();
   }

   public static enum Phase {
      WORLD,
      TASK,
      CHUNK,
      PLAYER,
      SKIN,
      TEXTURE,
      MODEL,
      TICK,
      TERRAIN,
      REBUILD,
      ENTITIES,
      DISPLAY,
      PLAYERS,
      STANDS,
      OTHER,
      TILE,
      PLACEHOLDER,
      SKINUPLOAD,
      SKINPARSE,
      SHADOWS,
      LABELS,
      SUBMIT,
      RESPAWN,
      RENDERERS,
      LOADRENDERERS,
      FRUSTUM,
      UNLOAD,
      STOPTASK,
      ARCRELEASE;
   }
}
