package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;

public final class WorkerSpin {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.workerSpinAB");
   private static final long LONG_US = Long.getLong("aetheris.diag.workerSpinUs", 250L);
   private static final long SHORT_US = 12L;
   private static int row;
   private static boolean applied;
   private static long wakes = -1L;
   private static long wakeNs;

   private WorkerSpin() {
   }

   static void apply(ArcRenderer r) {
      if (AB && r != null) {
         boolean want = (150 & 1 << row) != 0;
         if (want != applied && r.tune(11, want ? LONG_US : 12L)) {
            applied = want;
         }
      }
   }

   public static String finish() {
      ArcStats s = ArcFrame.traceStats();
      long w = s == null ? 0L : s.workerWakes;
      long ns = s == null ? 0L : s.workerWakeNs;
      boolean valid = wakes >= 0L && w >= wakes && ns >= wakeNs;
      String fields = "," + (applied ? 1 : 0) + "," + (valid ? w - wakes : -1L) + "," + (valid ? ns - wakeNs : -1L);
      wakes = w;
      wakeNs = ns;
      row = row + 1 & 7;
      return fields;
   }
}
