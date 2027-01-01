package dev.aetheris.mc189.perf.limits;

import dev.aetheris.mc189.perf.Opt;

public final class FastLabels {
   public static final boolean OP_AB = Boolean.getBoolean("aetheris.diag.labelOpAB");
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.labelFastAB") || OP_AB;
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.labelFastCheck");
   public static final boolean COUNT = AB || CHECK;
   public static final boolean PAIR = "labelfast".equals(System.getProperty("aetheris.abshot.opt"));
   private static final boolean ON = Opt.enabled("labelfast");
   private static final boolean OP = Opt.enabled("labelop");
   public static boolean abOff;
   public static boolean drawn;
   private static volatile boolean rowOn = !AB;
   private static int row;
   static long fast;
   static long slow;
   static long ops;

   private FastLabels() {
   }

   public static boolean on() {
      return ON && !abOff && (OP_AB || rowOn);
   }

   public static boolean op() {
      return OP && (!OP_AB || rowOn);
   }

   public static String finishRow() {
      String fields = "," + ((OP_AB ? !op() : !on()) ? 0 : 1) + "," + fast + "," + slow + "," + ops;
      ops = 0L;
      slow = 0L;
      fast = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }
}
