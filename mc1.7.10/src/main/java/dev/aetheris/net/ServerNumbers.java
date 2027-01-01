package dev.aetheris.net;

public final class ServerNumbers {
   static final int PARTICLES = 16384;
   static final float PUSH = 100.0F;
   static final float RAIN = 8.0F;
   static final float FLY = 10.0F;
   static final float USUAL_FLY = 0.05F;
   static final float ABSORPTION = 16384.0F;

   private ServerNumbers() {
   }

   public static int particles(int count) {
      return Math.min(count, 16384);
   }

   public static float push(float motion) {
      return Float.isNaN(motion) ? 0.0F : Math.max(-100.0F, Math.min(100.0F, motion));
   }

   public static float flySpeed(float speed) {
      return Float.isNaN(speed) ? 0.05F : Math.max(-10.0F, Math.min(10.0F, speed));
   }

   public static float absorption(float health) {
      return Math.min(health, 16384.0F);
   }

   public static float splashes(float strength) {
      return Float.isNaN(strength) ? 0.0F : Math.max(-8.0F, Math.min(8.0F, strength));
   }
}
