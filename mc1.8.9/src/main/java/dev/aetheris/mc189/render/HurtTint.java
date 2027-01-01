package dev.aetheris.mc189.render;

public final class HurtTint {
   public static volatile float r = 1.0F;
   public static volatile float g = 0.0F;
   public static volatile float b = 0.0F;
   public static volatile float a = 0.3F;

   private HurtTint() {
   }

   public static void set(float red, float green, float blue, float alpha) {
      r = red;
      g = green;
      b = blue;
      a = alpha;
   }

   public static void reset() {
      set(1.0F, 0.0F, 0.0F, 0.3F);
   }
}
