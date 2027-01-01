package dev.aetheris.mc189.gui;

import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public final class Draw {
   private Draw() {
   }

   public static void rect(float x0, float y0, float x1, float y1, int argb) {
      int a = argb >>> 24;
      if (a != 0 && !(x1 <= x0) && !(y1 <= y0)) {
         C_37925375.m_94088189();
         C_37925375.m_52015173();
         C_37925375.m_55656894(770, 771, 1, 0);
         C_37925375.m_64365553((argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, a / 255.0F);
         C_96603444 t = C_96603444.m_23865043();
         C_93396801 w = t.m_74061400();
         w.m_90389466(7, C_90362304.f_63729920);
         w.m_07150154(x0, y1, 0.0).m_27858740();
         w.m_07150154(x1, y1, 0.0).m_27858740();
         w.m_07150154(x1, y0, 0.0).m_27858740();
         w.m_07150154(x0, y0, 0.0).m_27858740();
         t.m_70070273();
         C_37925375.m_33736929();
      }
   }

   public static void outline(float x0, float y0, float x1, float y1, float thickness, int argb) {
      rect(x0, y0, x1, y0 + thickness, argb);
      rect(x0, y1 - thickness, x1, y1, argb);
      rect(x0, y0 + thickness, x0 + thickness, y1 - thickness, argb);
      rect(x1 - thickness, y0 + thickness, x1, y1 - thickness, argb);
   }

   public static void endOverlay() {
      C_37925375.m_33736929();
      C_37925375.m_72824863();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public static int mix(int from, int to, float t) {
      if (t <= 0.0F) {
         return from;
      } else if (t >= 1.0F) {
         return to;
      } else {
         int a = lerp(from >>> 24, to >>> 24, t);
         int r = lerp(from >> 16 & 0xFF, to >> 16 & 0xFF, t);
         int g = lerp(from >> 8 & 0xFF, to >> 8 & 0xFF, t);
         int b = lerp(from & 0xFF, to & 0xFF, t);
         return a << 24 | r << 16 | g << 8 | b;
      }
   }

   private static int lerp(int a, int b, float t) {
      return Math.round(a + (b - a) * t);
   }

   public static int withAlpha(int argb, int alpha) {
      return alpha << 24 | argb & 16777215;
   }
}
