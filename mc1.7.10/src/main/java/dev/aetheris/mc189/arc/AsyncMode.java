package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;

public final class AsyncMode {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.asyncAB");
   private static int row;
   private static boolean applied = true;

   private AsyncMode() {
   }

   static void apply(ArcRenderer r) {
      if (AB && r != null) {
         boolean want = (150 & 1 << row) != 0;
         if (want != applied && r.tune(6, want ? 1L : 0L)) {
            applied = want;
         }
      }
   }

   public static String finish() {
      String fields = "," + (applied ? 1 : 0);
      row = row + 1 & 7;
      return fields;
   }
}
