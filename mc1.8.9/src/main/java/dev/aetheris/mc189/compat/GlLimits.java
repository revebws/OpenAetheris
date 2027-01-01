package dev.aetheris.mc189.compat;

public final class GlLimits {
   private GlLimits() {
   }

   public static float unit(float v) {
      return v > 1.0F ? 1.0F : (v > 0.0F ? v : 0.0F);
   }
}
