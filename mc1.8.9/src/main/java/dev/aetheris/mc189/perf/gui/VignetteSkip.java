package dev.aetheris.mc189.perf.gui;

public final class VignetteSkip {
   private static final float LIMIT = 1.4901161E-8F;
   private static float color = 1.0F;
   private static long skipped;
   public static boolean abOff;

   private VignetteSkip() {
   }

   public static void color(float r, float g, float b) {
      color = Math.max(Math.abs(r), Math.max(Math.abs(g), Math.abs(b)));
   }

   public static boolean skip() {
      if (!abOff && color <= 1.4901161E-8F) {
         skipped++;
         return true;
      } else {
         return false;
      }
   }

   public static long skipped() {
      return skipped;
   }
}
