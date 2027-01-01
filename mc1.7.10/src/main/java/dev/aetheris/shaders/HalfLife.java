package dev.aetheris.shaders;

public final class HalfLife {
   private static final double SECONDS_PER_UNIT = 0.1;

   private HalfLife() {
   }

   public static double toward(double from, double to, double seconds, double constant) {
      if (!Double.isFinite(to)) {
         return Double.isFinite(from) ? from : 0.0;
      } else if (constant > 0.0 && Double.isFinite(from)) {
         double halfLives = seconds / (constant * 0.1);
         return to + (from - to) * Math.pow(0.5, halfLives);
      } else {
         return to;
      }
   }

   public static double wetness(double from, double rain, double seconds, PackConfig pack) {
      boolean gettingWet = rain > from;
      return toward(from, rain, seconds, gettingWet ? pack.drynessHalflife : pack.wetnessHalflife);
   }
}
