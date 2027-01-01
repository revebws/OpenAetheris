package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.arc.api.ArcSwitches;
import dev.aetheris.arc.api.StatRows;
import dev.aetheris.mc189.diag.ThreadCycles;
import java.util.Locale;

public final class ArcRow {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.fpslog.arc");
   public static final String HEADER = ",ent_passes,ent_draws,ent_instances,ent_gpu_us,terrain_cmds,terrain_quads,terrain_gpu_us,compat_draws,compat_api_draws,compat_vertices,compat_state_calls,compat_labels,compat_label_groups,compat_labels_faint_tested,submit_cpu_us,terrain_cpu_us,entity_cpu_us,compat_cpu_us,ring_wait_us,compat_passes,terrain_passes,gpu_pass_us,gpu_frame_us,client_cpu_us,client_busy,arc_row"
      + (Boolean.getBoolean("aetheris.diag.stream") ? ",cmd_bytes,vtx_bytes,stream_ops" : "");
   private static final String EMPTY = ",,,,,,,,,,,,,,,,,,,,,,,,,,1";
   private static final StatRows ROWS = new StatRows();
   private static boolean running;
   private static double cyclesPerNs;
   private static final boolean STREAM = Boolean.getBoolean("aetheris.diag.stream");
   private static long[] lastStream;

   private ArcRow() {
   }

   public static void rowEnds() {
      running = true;
      ArcRenderer r = ArcFrame.renderer();
      long cycles = ThreadCycles.now();
      long nanos = System.nanoTime();
      boolean snapshot = r != null && ArcSwitches.statSnap && !AsyncMode.AB && r.workerStats() != null;
      ArcStats s = null;
      if (snapshot) {
         s = r.statsSnapshot();
      } else if (r != null) {
         s = r.stats();
         ArcCompat compat = r.compat();
         s.compat = compat == null ? null : compat.stats();
      }

      ROWS.rowEnds(s, snapshot, cycles, nanos);
   }

   public static String before() {
      return ROWS.before == null ? null : columns(ROWS.before);
   }

   public static String own() {
      return ROWS.own == null ? null : columns(ROWS.own);
   }

   static boolean takesSnapshots() {
      return running;
   }

   static ArcStats newest() {
      return ROWS.newest();
   }

   public static String stream() {
      ArcRenderer r = ArcFrame.renderer();
      if (!STREAM) {
         return "";
      } else if (r == null) {
         return ",,,";
      } else {
         long[] t = r.streamStats();
         long[] o = lastStream;
         lastStream = t;
         if (t != null && o != null && t[0] > o[0]) {
            double f = t[0] - o[0];
            StringBuilder sb = new StringBuilder(256);
            sb.append(String.format(Locale.ROOT, ",%.1f,%.1f,", (t[1] - o[1]) / f, (t[2] - o[2]) / f));
            boolean first = true;

            for (int op = 0; op < 128; op++) {
               long n = t[3 + op * 2] - o[3 + op * 2];
               long w = t[4 + op * 2] - o[4 + op * 2];
               if (n != 0L) {
                  if (!first) {
                     sb.append('|');
                  }

                  first = false;
                  sb.append(op).append(':').append(String.format(Locale.ROOT, "%.2f/%.1f", n / f, w / f));
               }
            }

            return sb.toString();
         } else {
            return ",,,";
         }
      }
   }

   private static String columns(StatRows.Row r) {
      ArcStats o = r.from;
      ArcStats s = r.to;
      if (o == null) {
         return ",,,,,,,,,,,,,,,,,,,,,,,,,,1";
      } else {
         long[] oc = o.compat;
         long[] c = s.compat;
         double frames = Math.max(1L, s.frames - o.frames);
         String compatCols = c != null && oc != null
            ? String.format(
               Locale.ROOT,
               ",%.1f,%.1f,%.0f,%.1f,%.1f,%.1f,%.1f",
               (c[1] - oc[1]) / frames,
               (c[4] - oc[4]) / frames,
               (c[3] - oc[3]) / frames,
               (c[8] - oc[8]) / frames,
               (c[11] - oc[11]) / frames,
               (c[12] - oc[12]) / frames,
               (c[13] - oc[13]) / frames
            )
            : ",,,,,,,";
         String cpuCols = String.format(
            Locale.ROOT,
            ",%.1f,%.1f,%.1f,%s,%s",
            (s.cpuSubmitNs - o.cpuSubmitNs) / 1000.0 / frames,
            (s.terrainCpuNs - o.terrainCpuNs) / 1000.0 / frames,
            (s.entityCpuNs - o.entityCpuNs) / 1000.0 / frames,
            c != null && oc != null ? String.format(Locale.ROOT, "%.1f", (c[7] - oc[7]) / 1000.0 / frames) : "",
            r.ringWaitNs < 0L ? "" : String.format(Locale.ROOT, "%.1f", r.ringWaitNs / 1000.0 / frames)
         );
         double gf = Math.max(1L, s.gpuFrames - o.gpuFrames);
         String passCols = String.format(
            Locale.ROOT,
            ",%s,%.3f,%.1f,%.1f",
            c != null && oc != null ? String.format(Locale.ROOT, "%.3f", (c[0] - oc[0]) / frames) : "",
            (s.terrainPasses - o.terrainPasses) / frames,
            (s.gpuPassNs - o.gpuPassNs) / 1000.0 / gf,
            (s.gpuFrameNs - o.gpuFrameNs) / 1000.0 / gf
         );
         String clientCols = ",,";
         if (r.cycles >= 0L && r.nanos > 0L) {
            if (cyclesPerNs == 0.0) {
               cyclesPerNs = ThreadCycles.perNanosecond(5);
            }

            if (cyclesPerNs > 0.0) {
               double busyNs = r.cycles / cyclesPerNs;
               clientCols = String.format(Locale.ROOT, ",%.1f,%.3f", busyNs / 1000.0 / frames, busyNs / r.nanos);
            }
         }

         double ep = Math.max(1L, s.entityPasses - o.entityPasses);
         double tp = Math.max(1L, s.terrainPasses - o.terrainPasses);
         return String.format(
               Locale.ROOT,
               ",%d,%.1f,%.1f,%.1f,%.1f,%.0f,%.1f",
               s.entityPasses - o.entityPasses,
               (s.entityDraws - o.entityDraws) / ep,
               (s.entityInstances - o.entityInstances) / ep,
               (s.entityGpuNs - o.entityGpuNs) / 1000.0 / gf,
               (s.terrainCmds - o.terrainCmds) / tp,
               (s.terrainQuads - o.terrainQuads) / tp,
               (s.terrainGpuNs - o.terrainGpuNs) / 1000.0 / gf
            )
            + compatCols
            + cpuCols
            + passCols
            + clientCols
            + ",1";
      }
   }
}
