package dev.aetheris.mc189.perf;

public final class YieldAb {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.yieldAB");
   private static int row;
   public static volatile boolean yield = false;

   private YieldAb() {
   }

   public static String finish() {
      String f = "," + (yield ? 1 : 0);
      row = row + 1 & 7;
      yield = (150 & 1 << row) != 0;
      return f;
   }
}
