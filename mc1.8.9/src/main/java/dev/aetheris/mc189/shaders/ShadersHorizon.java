package dev.aetheris.mc189.shaders;

import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

final class ShadersHorizon {
   private static final double TOP = 16.0;
   private static final double BOTTOM = -16.0;

   private ShadersHorizon() {
   }

   static double radius(double far) {
      return Math.min(384.0, Math.sqrt(Math.max(far * far - 256.0, 1.0)) * 0.9);
   }

   static void draw(double far) {
      double R = radius(far);
      C_96603444 t = C_96603444.m_23865043();
      C_93396801 w = t.m_74061400();
      w.m_90389466(7, C_90362304.f_63729920);

      for (int i = 0; i < 8; i++) {
         double a0 = (Math.PI / 4) * i;
         double a1 = (Math.PI / 4) * (i + 1);
         double x0 = Math.cos(a0) * R;
         double z0 = Math.sin(a0) * R;
         double x1 = Math.cos(a1) * R;
         double z1 = Math.sin(a1) * R;
         quad(w, x0, 16.0, z0, x1, 16.0, z1, x1, -16.0, z1, x0, -16.0, z0);
         quad(w, x0, -16.0, z0, x1, -16.0, z1, x1, 16.0, z1, x0, 16.0, z0);
         quad(w, 0.0, -16.0, 0.0, x0, -16.0, z0, x1, -16.0, z1, 0.0, -16.0, 0.0);
         quad(w, 0.0, -16.0, 0.0, x1, -16.0, z1, x0, -16.0, z0, 0.0, -16.0, 0.0);
      }

      t.m_70070273();
   }

   private static void quad(
      C_93396801 w, double ax, double ay, double az, double bx, double by, double bz, double cx, double cy, double cz, double dx, double dy, double dz
   ) {
      w.m_07150154(ax, ay, az).m_27858740();
      w.m_07150154(bx, by, bz).m_27858740();
      w.m_07150154(cx, cy, cz).m_27858740();
      w.m_07150154(dx, dy, dz).m_27858740();
   }
}
