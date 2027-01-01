package dev.aetheris.mc189.compat;

public final class RefFast {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.refFastAB");
   public static final boolean COUNT = AB;
   static long calls;
   static long scans;
   private static volatile boolean rowOn = !AB;
   private static int row;

   private RefFast() {
   }

   static boolean on() {
      return rowOn;
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + calls + "," + scans;
      scans = 0L;
      calls = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }
}
