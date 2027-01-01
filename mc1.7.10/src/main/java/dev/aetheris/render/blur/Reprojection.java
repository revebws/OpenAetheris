package dev.aetheris.render.blur;

public final class Reprojection {
   private Reprojection() {
   }

   public static void between(float[] projection, double[] viewThen, double[] viewNow, double wayX, double wayY, double wayZ, float[] out) {
      double[] moved = (double[])viewThen.clone();

      for (int r = 0; r < 4; r++) {
         moved[12 + r] = moved[12 + r] + (viewThen[r] * wayX + viewThen[4 + r] * wayY + viewThen[8 + r] * wayZ);
      }

      double[] p = toDouble(projection);
      double[] m = multiply(multiply(p, multiply(moved, invert(viewNow))), invert(p));

      for (int i = 0; i < 16; i++) {
         out[i] = (float)m[i];
      }
   }

   public static void steady(float[] projection, float[] view, float[] shaken, float[] seen, double[] steady) {
      double[] shake = toDouble(shaken);
      System.arraycopy(multiply(invert(shake), toDouble(view)), 0, steady, 0, 16);
      double[] p = multiply(toDouble(projection), shake);

      for (int i = 0; i < 16; i++) {
         seen[i] = (float)p[i];
      }
   }

   public static void box(float[] projection, double[] viewNow, double minX, double minY, double minZ, double maxX, double maxY, double maxZ, float[] out) {
      double[] unit = identity();
      double[] min = new double[]{minX, minY, minZ};
      double[] max = new double[]{maxX, maxY, maxZ};

      for (int i = 0; i < 3; i++) {
         double half = Math.max(1.0E-6, (max[i] - min[i]) / 2.0);
         unit[i * 5] = 1.0 / half;
         unit[12 + i] = -(max[i] + min[i]) / 2.0 / half;
      }

      double[] m = multiply(unit, multiply(invert(viewNow), invert(toDouble(projection))));

      for (int i = 0; i < 16; i++) {
         out[i] = (float)m[i];
      }
   }

   public static float longestWay(float[] before, float[] projection, double near, int width, int height) {
      double close = near <= 0.0 ? 1.0 : (projection[14] - projection[10] * near) / near;
      double longest = 0.0;

      for (int i = 0; i < 18; i++) {
         double x = i % 3 - 1;
         double y = i / 3 % 3 - 1;
         double z = i < 9 ? 1.0 : Math.max(-1.0, Math.min(1.0, close));
         double w = before[3] * x + before[7] * y + before[11] * z + before[15];
         if (w <= 1.0E-6) {
            return Float.MAX_VALUE;
         }

         double dx = ((before[0] * x + before[4] * y + before[8] * z + before[12]) / w - x) * width / 2.0;
         double dy = ((before[1] * x + before[5] * y + before[9] * z + before[13]) / w - y) * height / 2.0;
         longest = Math.max(longest, dx * dx + dy * dy);
      }

      return (float)Math.sqrt(longest);
   }

   public static boolean flat(float[] before, int width, int height) {
      for (int i = 0; i < 9; i++) {
         float x = i % 3 - 1;
         float y = i / 3 - 1;
         float w0 = at(before, 3, x, y, -1.0F);
         float w1 = at(before, 3, x, y, 1.0F);
         if (!(w0 > 1.0E-4F) || !(w1 > 1.0E-4F)) {
            return false;
         }

         float dx = (at(before, 0, x, y, -1.0F) / w0 - at(before, 0, x, y, 1.0F) / w1) * width * 0.5F;
         float dy = (at(before, 1, x, y, -1.0F) / w0 - at(before, 1, x, y, 1.0F) / w1) * height * 0.5F;
         if (!(dx * dx + dy * dy < 0.04F)) {
            return false;
         }
      }

      return true;
   }

   private static float at(float[] m, int row, float x, float y, float z) {
      return m[row] * x + m[4 + row] * y + m[8 + row] * z + m[12 + row];
   }

   static double[] toDouble(float[] m) {
      double[] d = new double[16];

      for (int i = 0; i < 16; i++) {
         d[i] = m[i];
      }

      return d;
   }

   static double[] identity() {
      double[] m = new double[16];
      m[0] = m[5] = m[10] = m[15] = 1.0;
      return m;
   }

   static double[] multiply(double[] a, double[] b) {
      double[] r = new double[16];

      for (int c = 0; c < 4; c++) {
         for (int row = 0; row < 4; row++) {
            double s = 0.0;

            for (int k = 0; k < 4; k++) {
               s += a[k * 4 + row] * b[c * 4 + k];
            }

            r[c * 4 + row] = s;
         }
      }

      return r;
   }

   static double[] invert(double[] m) {
      double[][] a = new double[4][8];

      for (int r = 0; r < 4; r++) {
         for (int c = 0; c < 4; c++) {
            a[r][c] = m[c * 4 + r];
         }

         a[r][4 + r] = 1.0;
      }

      for (int c = 0; c < 4; c++) {
         int p = c;

         for (int r = c + 1; r < 4; r++) {
            if (Math.abs(a[r][c]) > Math.abs(a[p][c])) {
               p = r;
            }
         }

         if (Math.abs(a[p][c]) < 1.0E-300) {
            return identity();
         }

         double[] swap = a[c];
         a[c] = a[p];
         a[p] = swap;
         double d = a[c][c];

         for (int k = 0; k < 8; k++) {
            a[c][k] = a[c][k] / d;
         }

         for (int rx = 0; rx < 4; rx++) {
            if (rx != c) {
               double f = a[rx][c];

               for (int k = 0; k < 8; k++) {
                  a[rx][k] = a[rx][k] - f * a[c][k];
               }
            }
         }
      }

      double[] out = new double[16];

      for (int rxx = 0; rxx < 4; rxx++) {
         for (int c = 0; c < 4; c++) {
            out[c * 4 + rxx] = a[rxx][4 + c];
         }
      }

      return out;
   }

   static void straighten(double[] m) {
      for (int c = 0; c < 3; c++) {
         for (int b = 0; b < c; b++) {
            double dot = m[c * 4] * m[b * 4] + m[c * 4 + 1] * m[b * 4 + 1] + m[c * 4 + 2] * m[b * 4 + 2];

            for (int r = 0; r < 3; r++) {
               m[c * 4 + r] = m[c * 4 + r] - dot * m[b * 4 + r];
            }
         }

         double length = Math.sqrt(m[c * 4] * m[c * 4] + m[c * 4 + 1] * m[c * 4 + 1] + m[c * 4 + 2] * m[c * 4 + 2]);

         for (int r = 0; r < 3; r++) {
            m[c * 4 + r] = m[c * 4 + r] / Math.max(length, 1.0E-12);
         }
      }
   }

   static double[] power(double[] m, double times) {
      double wx = (m[6] - m[9]) / 2.0;
      double wy = (m[8] - m[2]) / 2.0;
      double wz = (m[1] - m[4]) / 2.0;
      double sin = Math.sqrt(wx * wx + wy * wy + wz * wz);
      double angle = Math.atan2(sin, (m[0] + m[5] + m[10] - 1.0) / 2.0);
      double[] r = identity();
      if (sin > 1.0E-12) {
         wx /= sin;
         wy /= sin;
         wz /= sin;
         double c = Math.cos(angle * times);
         double s = Math.sin(angle * times);
         double t = 1.0 - c;
         r[0] = c + wx * wx * t;
         r[1] = wx * wy * t + wz * s;
         r[2] = wx * wz * t - wy * s;
         r[4] = wx * wy * t - wz * s;
         r[5] = c + wy * wy * t;
         r[6] = wy * wz * t + wx * s;
         r[8] = wx * wz * t + wy * s;
         r[9] = wy * wz * t - wx * s;
         r[10] = c + wz * wz * t;
      }

      for (int i = 12; i < 15; i++) {
         r[i] = m[i] * times;
      }

      return r;
   }
}
