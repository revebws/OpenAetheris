package dev.aetheris.mc1710.perf.cull;

import net.minecraft.unmapped.C_26019040;

public final class ParticleCull {
   private ParticleCull() {
   }

   public static boolean visible(C_26019040 frustum, float x, float y, float z, float size) {
      if (frustum == null) {
         return true;
      } else {
         float[][] planes = frustum.f_03140324;
         float r = 0.2F * size + 0.3F;

         for (int i = 0; i < 6; i++) {
            float[] p = planes[i];
            if (p[0] * x + p[1] * y + p[2] * z + p[3] < -r) {
               return false;
            }
         }

         return true;
      }
   }
}
