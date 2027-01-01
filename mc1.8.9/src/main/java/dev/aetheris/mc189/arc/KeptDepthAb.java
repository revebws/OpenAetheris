package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;

public final class KeptDepthAb {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.keptDepthAB");
   private static int row;
   private static int applied = -1;

   private KeptDepthAb() {
   }

   static void apply(ArcRenderer r) {
      if (AB && r != null) {
         int want = (150 & 1 << row) != 0 ? 1 : 0;
         if (want != applied && r.tune(15, want)) {
            applied = want;
         }
      }
   }

   public static String finish() {
      String f = "," + (applied == 1 ? 1 : 0);
      row = row + 1 & 7;
      return f;
   }
}
