package dev.aetheris.module;

public final class LightNumbers {
   public static final int CELL = 4;
   public static final int DIGIT_VERTEX = 6;
   public static final int LINE_VERTEX = 4;
   private static final float PIXEL = 0.0625F;
   private static final float TALL = 7.0F;
   private static final float ABOVE = 0.012F;
   private static final float INSET = 0.06F;

   private LightNumbers() {
   }

   public static int digitRoom(int blocks) {
      return blocks * 2 * 4 * 6;
   }

   public static int frameRoom(int blocks) {
      return blocks * 8 * 4;
   }

   public static int digits(int[] cells, int blocks, int ox, int oy, int oz, int side, int[] widths, int darkUpTo, int dark, int lit, int[] out) {
      MapView view = new MapView(side * 90.0F);
      int n = 0;

      for (int i = 0; i < blocks; i++) {
         int level = cells[i * 4 + 3];
         int color = level <= darkUpTo ? dark : lit;
         if (color != 0) {
            float x = cells[i * 4] - ox + 0.5F;
            float y = height(cells[i * 4 + 1], oy);
            float z = cells[i * 4 + 2] - oz + 0.5F;
            int tens = level / 10;
            int ones = level % 10;
            float width = (tens > 0 ? widths[tens] : 0) + widths[ones] - 1;
            float left = -width / 2.0F;
            if (tens > 0) {
               n = digit(out, n, view, x, y, z, left, widths[tens], tens, abgr(color));
               left += widths[tens];
            }

            n = digit(out, n, view, x, y, z, left, widths[ones], ones, abgr(color));
         }
      }

      return n;
   }

   private static int digit(int[] out, int n, MapView view, float x, float y, float z, float left, int width, int digit, int abgr) {
      float u0 = digit / 16.0F;
      float u1 = u0 + width / 128.0F;
      float v0 = 0.1875F;
      float v1 = v0 + 0.0546875F;
      n = corner(out, n, view, x, y, z, left, -3.5F, u0, v0, abgr);
      n = corner(out, n, view, x, y, z, left, 3.5F, u0, v1, abgr);
      n = corner(out, n, view, x, y, z, left + width, 3.5F, u1, v1, abgr);
      return corner(out, n, view, x, y, z, left + width, -3.5F, u1, v0, abgr);
   }

   private static int corner(int[] out, int n, MapView view, float x, float y, float z, float px, float py, float u, float v, int abgr) {
      px *= 0.0625F;
      py *= 0.0625F;
      out[n] = Float.floatToRawIntBits(x + (float)view.worldX(px, py));
      out[n + 1] = Float.floatToRawIntBits(y);
      out[n + 2] = Float.floatToRawIntBits(z + (float)view.worldZ(px, py));
      out[n + 3] = Float.floatToRawIntBits(u);
      out[n + 4] = Float.floatToRawIntBits(v);
      out[n + 5] = abgr;
      return n + 6;
   }

   public static int frames(int[] cells, int blocks, int ox, int oy, int oz, int darkUpTo, int color, int[] out) {
      int n = 0;

      for (int i = 0; i < blocks; i++) {
         if (cells[i * 4 + 3] <= darkUpTo) {
            float x0 = cells[i * 4] - ox + 0.06F;
            float z0 = cells[i * 4 + 2] - oz + 0.06F;
            float y = height(cells[i * 4 + 1], oy);
            float x1 = x0 + 1.0F - 0.12F;
            float z1 = z0 + 1.0F - 0.12F;
            n = line(out, n, x0, z0, x1, z0, y, abgr(color));
            n = line(out, n, x1, z0, x1, z1, y, abgr(color));
            n = line(out, n, x1, z1, x0, z1, y, abgr(color));
            n = line(out, n, x0, z1, x0, z0, y, abgr(color));
         }
      }

      return n;
   }

   private static int line(int[] out, int n, float x0, float z0, float x1, float z1, float y, int abgr) {
      for (int end = 0; end < 2; end++) {
         out[n] = Float.floatToRawIntBits(end == 0 ? x0 : x1);
         out[n + 1] = Float.floatToRawIntBits(y);
         out[n + 2] = Float.floatToRawIntBits(end == 0 ? z0 : z1);
         out[n + 3] = abgr;
         n += 4;
      }

      return n;
   }

   private static float height(int sixteenths, int oy) {
      return (sixteenths - oy * 16) / 16.0F + 0.012F;
   }

   static int abgr(int argb) {
      return argb & -16711936 | argb >> 16 & 0xFF | (argb & 0xFF) << 16;
   }
}
