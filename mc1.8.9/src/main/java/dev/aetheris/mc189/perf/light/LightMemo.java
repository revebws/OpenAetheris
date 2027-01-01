package dev.aetheris.mc189.perf.light;

import java.util.concurrent.atomic.LongAdder;

public final class LightMemo {
   private static final String AB_MODE = System.getProperty("aetheris.diag.lightMemoAB", "");
   public static final boolean AB_TILES = "tiles".equalsIgnoreCase(AB_MODE);
   public static final boolean AB = AB_TILES || "true".equalsIgnoreCase(AB_MODE);
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.lightMemoCheck");
   public static final boolean EPOCH_AB = Boolean.getBoolean("aetheris.diag.lightEpochAB");
   public static final boolean COUNT = AB || CHECK || EPOCH_AB;
   public static int epoch;
   private static Thread clientThread;
   private static boolean anyThread = EPOCH_AB;
   private static final LongAdder HITS = new LongAdder();
   private static final LongAdder MISSES = new LongAdder();
   private static final LongAdder MISMATCHES = new LongAdder();
   private static volatile boolean rowOn = !AB;
   private static int row;

   private LightMemo() {
   }

   public static void clientThread() {
      clientThread = Thread.currentThread();
   }

   public static void changed() {
      Thread client = clientThread;
      if (Thread.currentThread() == client || client == null || anyThread) {
         epoch++;
      }
   }

   public static boolean on() {
      return LightGate.ENTITIES && (AB_TILES || rowOn);
   }

   public static boolean tileOn() {
      return LightGate.OPEN && rowOn;
   }

   public static void hit() {
      HITS.increment();
   }

   public static void miss() {
      MISSES.increment();
   }

   public static void check(int kept, int vanilla) {
      if (kept != vanilla) {
         MISMATCHES.increment();
      }
   }

   public static long mismatches() {
      return MISMATCHES.sum();
   }

   public static String finishRow() {
      String fields = ","
         + (rowOn ? 1 : 0)
         + ","
         + HITS.sumThenReset()
         + ","
         + MISSES.sumThenReset()
         + ","
         + MISMATCHES.sumThenReset()
         + (EPOCH_AB ? "," + (anyThread ? 0 : 1) : "");
      if (AB || EPOCH_AB) {
         row = row + 1 & 7;
         boolean on = (150 & 1 << row) != 0;
         if (AB) {
            rowOn = on;
         } else {
            anyThread = !on;
         }
      }

      return fields;
   }
}
