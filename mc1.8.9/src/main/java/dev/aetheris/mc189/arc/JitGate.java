package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;

public final class JitGate {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.jitGateAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.jitGateCheck");
   public static final boolean COUNT = AB || CHECK;
   public static int off;
   private static int row;
   static long entityFast;
   static long entityFull;
   static long entityMismatches;
   public static long compatCalls;
   public static long compatMismatches;

   private JitGate() {
   }

   public static void entityMismatch(String what) {
      entityMismatches++;
      if (entityMismatches <= 8L) {
         AetherisClient.LOGGER.warn("[jitgate] entity fast path took {}", what);
      }
   }

   public static void compatMismatch(String what) {
      compatMismatches++;
      if (compatMismatches <= 8L) {
         AetherisClient.LOGGER.warn("[jitgate] compat arithmetic said supported, the checks said {}", what);
      }
   }

   public static String finishRow() {
      String s = "," + (off ^ 1) + "," + entityFast + "," + entityFull + "," + entityMismatches + "," + compatCalls + "," + compatMismatches;
      entityFast = 0L;
      entityFull = 0L;
      entityMismatches = 0L;
      compatCalls = 0L;
      compatMismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         off = 150 >>> row & 1 ^ 1;
      }

      return s;
   }
}
