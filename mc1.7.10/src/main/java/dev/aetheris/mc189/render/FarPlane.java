package dev.aetheris.mc189.render;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.shaders.Shaders;

public final class FarPlane {
   private static final double WORLD_HEIGHT = 256.0;
   public static float last;

   private FarPlane() {
   }

   public static float factor(float distance, float vanilla) {
      AetherisCore core = AetherisCore.get();
      boolean all = core != null && !core.modules.video.fog.get() && !Shaders.active();
      float factor = all && distance > 0.0F ? Math.max(vanilla, reach(distance) / distance) : vanilla;
      last = distance * factor;
      return factor;
   }

   static float reach(float distance) {
      double side = distance + 16.0;
      return (float)Math.sqrt(2.0 * side * side + 65536.0);
   }
}
