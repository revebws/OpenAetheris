package dev.aetheris.mc189.gui;

public final class Anim {
   private Anim() {
   }

   public static float approach(float current, float target, float dt, float speed) {
      float k = Math.min(1.0F, dt * speed);
      float next = current + (target - current) * k;
      return Math.abs(target - next) < 0.002F ? target : next;
   }
}
