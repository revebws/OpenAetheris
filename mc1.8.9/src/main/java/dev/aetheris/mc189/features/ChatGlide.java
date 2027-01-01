package dev.aetheris.mc189.features;

public final class ChatGlide {
   private static final float NANOS = 1.6E8F;
   static final float MOST = 20.0F;
   private float from;
   private long start;
   private boolean held;

   public float at(long now) {
      if (this.from == 0.0F) {
         return 0.0F;
      } else if (this.held) {
         return this.from;
      } else {
         float t = (float)(now - this.start) / 1.6E8F;
         if (t >= 1.0F) {
            this.from = 0.0F;
            return 0.0F;
         } else {
            float left = 1.0F - Math.max(0.0F, t);
            return this.from * left * left * left;
         }
      }
   }

   public void moved(int lines, long now) {
      this.from = Math.max(-20.0F, Math.min(20.0F, this.at(now) - lines));
      this.start = now;
   }

   public void stop() {
      this.from = 0.0F;
      this.held = false;
   }

   public void hold(float lines) {
      this.from = lines;
      this.held = true;
   }
}
