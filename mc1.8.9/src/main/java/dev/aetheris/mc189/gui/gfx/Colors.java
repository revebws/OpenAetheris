package dev.aetheris.mc189.gui.gfx;

import java.awt.Color;

public final class Colors {
   private Colors() {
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

   public static int alpha(int argb, float k) {
      return Math.round((argb >>> 24) * Math.max(0.0F, Math.min(1.0F, k))) << 24 | argb & 16777215;
   }

   public static int withAlpha(int argb, int a) {
      return a << 24 | argb & 16777215;
   }

   public static int hsv(float h, float s, float v, int a) {
      int rgb = Color.HSBtoRGB(h, s, v) & 16777215;
      return a << 24 | rgb;
   }

   public static float[] toHsv(int argb) {
      return Color.RGBtoHSB(argb >> 16 & 0xFF, argb >> 8 & 0xFF, argb & 0xFF, null);
   }
}
