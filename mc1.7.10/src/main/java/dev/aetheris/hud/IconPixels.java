package dev.aetheris.hud;

public final class IconPixels {
   private static final int POINTS = 8;

   private IconPixels() {
   }

   public static int[] fit(int[] argb, int from, int to) {
      if (from == to) {
         return (int[])argb.clone();
      } else {
         int[] out = new int[to * to];
         double step = (double)from / to;

         for (int y = 0; y < to; y++) {
            for (int x = 0; x < to; x++) {
               double left = x * step;
               double right = left + step;
               double top = y * step;
               double bottom = top + step;
               double a = 0.0;
               double r = 0.0;
               double g = 0.0;
               double b = 0.0;

               for (int sy = (int)top; sy < from && sy < bottom; sy++) {
                  double high = Math.min(bottom, (double)(sy + 1)) - Math.max(top, (double)sy);

                  for (int sx = (int)left; sx < from && sx < right; sx++) {
                     int c = argb[sy * from + sx];
                     double part = high * (Math.min(right, (double)(sx + 1)) - Math.max(left, (double)sx)) * (c >>> 24);
                     a += part;
                     r += part * (c >> 16 & 0xFF);
                     g += part * (c >> 8 & 0xFF);
                     b += part * (c & 0xFF);
                  }
               }

               out[y * to + x] = a <= 0.0
                  ? 0
                  : (int)Math.round(a / (step * step)) << 24 | (int)Math.round(r / a) << 16 | (int)Math.round(g / a) << 8 | (int)Math.round(b / a);
            }
         }

         return out;
      }
   }

   public static int[] server(int size) {
      int[] out = new int[size * size];

      for (int y = 0; y < size; y++) {
         for (int x = 0; x < size; x++) {
            int in = 0;

            for (int i = 0; i < 64; i++) {
               double px = (x + (i % 8 + 0.5) / 8.0) / size;
               double py = (y + (i / 8 + 0.5) / 8.0) / size;
               in += isServer(px, py < 0.5 ? py : 1.0 - py) ? 1 : 0;
            }

            out[y * size + x] = in * 255 / 64 << 24 | 16777215;
         }
      }

      return out;
   }

   private static boolean isServer(double x, double y) {
      double middle = 0.26;
      double lamp = Math.hypot(x - 0.24, y - middle);
      return inBox(x, y, 0.03, 0.07, 0.97, 0.45, 0.1) && lamp > 0.075 && !inBox(x, y, 0.48, middle - 0.045, 0.82, middle + 0.045, 0.045);
   }

   private static boolean inBox(double x, double y, double left, double top, double right, double bottom, double radius) {
      double dx = Math.max(0.0, Math.max(left + radius - x, x - right + radius));
      double dy = Math.max(0.0, Math.max(top + radius - y, y - bottom + radius));
      return Math.hypot(dx, dy) <= radius;
   }
}
