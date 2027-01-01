package dev.aetheris.mc189.perf.light;

import java.util.concurrent.atomic.LongAdder;

public final class FastLight {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.fastLightAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.fastLightCheck");
   public static final boolean COUNT = AB || CHECK;
   private static final LongAdder FAST = new LongAdder();
   private static final LongAdder NEIGHBOUR = new LongAdder();
   private static final LongAdder MISMATCHES = new LongAdder();
   private static volatile boolean rowOn = !AB;
   private static int row;

   private FastLight() {
   }

   public static boolean on() {
      return LightGate.OPEN && rowOn;
   }

   public static void fast() {
      FAST.increment();
   }

   public static void neighbour() {
      NEIGHBOUR.increment();
   }

   public static void check(int fast, int vanilla) {
      if (fast != vanilla) {
         MISMATCHES.increment();
      }
   }

   public static long mismatches() {
      return MISMATCHES.sum();
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + FAST.sumThenReset() + "," + NEIGHBOUR.sumThenReset() + "," + MISMATCHES.sumThenReset();
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }
}
