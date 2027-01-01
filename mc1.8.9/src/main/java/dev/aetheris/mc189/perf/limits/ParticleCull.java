package dev.aetheris.mc189.perf.limits;

import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.mixin.particles.EntityFXAccessor;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_59676445;

public final class ParticleCull {
   public static final int MAX_PARTICLES = Math.max(0, PerfConfig.integer("aetheris.particles.max", 0));
   private static C_59676445 helper;

   private ParticleCull() {
   }

   public static boolean visible(C_47540058 fx, float partialTicks, float scale) {
      return visible(fx, partialTicks, scale, planes());
   }

   public static float[][] planes() {
      C_59676445 h = helper;
      if (h == null) {
         helper = h = (C_59676445)C_59676445.m_47060041();
      }

      return h.f_03140324;
   }

   public static float scale(C_47540058 fx) {
      return ((EntityFXAccessor)fx).aetheris$getParticleScale();
   }

   public static boolean visible(C_47540058 fx, float partialTicks, float scale, float[][] planes) {
      float x = (float)(fx.f_59999765 + (fx.f_78826675 - fx.f_59999765) * partialTicks - C_47540058.f_37914722);
      float y = (float)(fx.f_90348373 + (fx.f_31030949 - fx.f_90348373) * partialTicks - C_47540058.f_59479165);
      float z = (float)(fx.f_88346412 + (fx.f_97691941 - fx.f_88346412) * partialTicks - C_47540058.f_68501249);
      float r = 0.2F * scale + 0.3F;

      for (int i = 0; i < 6; i++) {
         float[] p = planes[i];
         if (p[0] * x + p[1] * y + p[2] * z + p[3] < -r) {
            return false;
         }
      }

      return true;
   }
}
