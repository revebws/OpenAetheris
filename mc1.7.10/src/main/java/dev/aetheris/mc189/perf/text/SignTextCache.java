package dev.aetheris.mc189.perf.text;

public final class SignTextCache {
   private static double squared = Double.POSITIVE_INFINITY;

   private SignTextCache() {
   }

   public static double textDistanceSq() {
      return squared;
   }

   public static void setTextDistance(int blocks) {
      squared = blocks > 0 && blocks < 64 ? (double)blocks * blocks : Double.POSITIVE_INFINITY;
   }
}
