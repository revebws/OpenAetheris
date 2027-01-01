package dev.aetheris.core.setting;

import java.util.function.LongSupplier;

public final class Rainbow {
   public static final int MIN_SPEED = 1;
   public static final int MAX_SPEED = 100;
   public static final int DEFAULT_SPEED = 25;
   private static LongSupplier nanos = System::nanoTime;

   private Rainbow() {
   }

   public static void clock(LongSupplier nanoClock) {
      nanos = nanoClock;
   }

   public static double seconds() {
      return nanos.getAsLong() / 1.0E9;
   }

   static int color(int base, int speed) {
      return at(base, turn(speed));
   }

   public static float turn(int speed) {
      return round(seconds() * speed / 100.0);
   }

   public static float round(double turns) {
      float rest = (float)(turns - Math.floor(turns));
      return rest < 1.0F ? rest : 0.0F;
   }

   public static int at(int base, float hue) {
      int r = base >> 16 & 0xFF;
      int g = base >> 8 & 0xFF;
      int b = base & 0xFF;
      int max = Math.max(r, Math.max(g, b));
      int min = Math.min(r, Math.min(g, b));
      float saturation = max == 0 ? 0.0F : (float)(max - min) / max;
      if (max < 64 || saturation < 0.2F) {
         max = 255;
         saturation = 0.65F;
      }

      float h = hue * 6.0F;
      int sector = (int)h;
      float f = h - sector;
      int low = Math.round(max * (1.0F - saturation));
      int falling = Math.round(max * (1.0F - saturation * f));
      int rising = Math.round(max * (1.0F - saturation * (1.0F - f)));

      int rgb = switch (sector) {
         case 0 -> max << 16 | rising << 8 | low;
         case 1 -> falling << 16 | max << 8 | low;
         case 2 -> low << 16 | max << 8 | rising;
         case 3 -> low << 16 | falling << 8 | max;
         case 4 -> rising << 16 | low << 8 | max;
         default -> max << 16 | low << 8 | falling;
      };
      return base & 0xFF000000 | rgb;
   }
}
