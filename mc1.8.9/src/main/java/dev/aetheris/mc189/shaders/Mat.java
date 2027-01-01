package dev.aetheris.mc189.shaders;

final class Mat {
   private Mat() {
   }

   static double[] identity() {
      double[] m = new double[16];
      m[0] = m[5] = m[10] = m[15] = 1.0;
      return m;
   }

   static double[] mul(double[] a, double[] b) {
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

   static double[] rotate(double deg, double x, double y, double z) {
      double len = Math.sqrt(x * x + y * y + z * z);
      if (len == 0.0) {
         return identity();
      } else {
         x /= len;
         y /= len;
         z /= len;
         double a = Math.toRadians(deg);
         double c = Math.cos(a);
         double s = Math.sin(a);
         double t = 1.0 - c;
         double[] m = new double[16];
         m[0] = x * x * t + c;
         m[1] = y * x * t + z * s;
         m[2] = x * z * t - y * s;
         m[4] = x * y * t - z * s;
         m[5] = y * y * t + c;
         m[6] = y * z * t + x * s;
         m[8] = x * z * t + y * s;
         m[9] = y * z * t - x * s;
         m[10] = z * z * t + c;
         m[15] = 1.0;
         return m;
      }
   }

   static double[] translate(double x, double y, double z) {
      double[] m = identity();
      m[12] = x;
      m[13] = y;
      m[14] = z;
      return m;
   }

   static double[] ortho(double l, double r, double b, double t, double n, double f) {
      double[] m = new double[16];
      m[0] = 2.0 / (r - l);
      m[5] = 2.0 / (t - b);
      m[10] = -2.0 / (f - n);
      m[12] = -(r + l) / (r - l);
      m[13] = -(t + b) / (t - b);
      m[14] = -(f + n) / (f - n);
      m[15] = 1.0;
      return m;
   }

   static double[] perspective(double fovY, double aspect, double n, double f) {
      double c = 1.0 / Math.tan(Math.toRadians(fovY) / 2.0);
      double[] m = new double[16];
      m[0] = c / aspect;
      m[5] = c;
      m[10] = -(f + n) / (f - n);
      m[11] = -1.0;
      m[14] = -2.0 * f * n / (f - n);
      return m;
   }

   static double[] transformDir(double[] m, double x, double y, double z) {
      return new double[]{m[0] * x + m[4] * y + m[8] * z, m[1] * x + m[5] * y + m[9] * z, m[2] * x + m[6] * y + m[10] * z};
   }

   static double[] inverse(double[] m) {
      double[] inv = new double[16];
      inv[0] = m[5] * m[10] * m[15] - m[5] * m[11] * m[14] - m[9] * m[6] * m[15] + m[9] * m[7] * m[14] + m[13] * m[6] * m[11] - m[13] * m[7] * m[10];
      inv[4] = -m[4] * m[10] * m[15] + m[4] * m[11] * m[14] + m[8] * m[6] * m[15] - m[8] * m[7] * m[14] - m[12] * m[6] * m[11] + m[12] * m[7] * m[10];
      inv[8] = m[4] * m[9] * m[15] - m[4] * m[11] * m[13] - m[8] * m[5] * m[15] + m[8] * m[7] * m[13] + m[12] * m[5] * m[11] - m[12] * m[7] * m[9];
      inv[12] = -m[4] * m[9] * m[14] + m[4] * m[10] * m[13] + m[8] * m[5] * m[14] - m[8] * m[6] * m[13] - m[12] * m[5] * m[10] + m[12] * m[6] * m[9];
      inv[1] = -m[1] * m[10] * m[15] + m[1] * m[11] * m[14] + m[9] * m[2] * m[15] - m[9] * m[3] * m[14] - m[13] * m[2] * m[11] + m[13] * m[3] * m[10];
      inv[5] = m[0] * m[10] * m[15] - m[0] * m[11] * m[14] - m[8] * m[2] * m[15] + m[8] * m[3] * m[14] + m[12] * m[2] * m[11] - m[12] * m[3] * m[10];
      inv[9] = -m[0] * m[9] * m[15] + m[0] * m[11] * m[13] + m[8] * m[1] * m[15] - m[8] * m[3] * m[13] - m[12] * m[1] * m[11] + m[12] * m[3] * m[9];
      inv[13] = m[0] * m[9] * m[14] - m[0] * m[10] * m[13] - m[8] * m[1] * m[14] + m[8] * m[2] * m[13] + m[12] * m[1] * m[10] - m[12] * m[2] * m[9];
      inv[2] = m[1] * m[6] * m[15] - m[1] * m[7] * m[14] - m[5] * m[2] * m[15] + m[5] * m[3] * m[14] + m[13] * m[2] * m[7] - m[13] * m[3] * m[6];
      inv[6] = -m[0] * m[6] * m[15] + m[0] * m[7] * m[14] + m[4] * m[2] * m[15] - m[4] * m[3] * m[14] - m[12] * m[2] * m[7] + m[12] * m[3] * m[6];
      inv[10] = m[0] * m[5] * m[15] - m[0] * m[7] * m[13] - m[4] * m[1] * m[15] + m[4] * m[3] * m[13] + m[12] * m[1] * m[7] - m[12] * m[3] * m[5];
      inv[14] = -m[0] * m[5] * m[14] + m[0] * m[6] * m[13] + m[4] * m[1] * m[14] - m[4] * m[2] * m[13] - m[12] * m[1] * m[6] + m[12] * m[2] * m[5];
      inv[3] = -m[1] * m[6] * m[11] + m[1] * m[7] * m[10] + m[5] * m[2] * m[11] - m[5] * m[3] * m[10] - m[9] * m[2] * m[7] + m[9] * m[3] * m[6];
      inv[7] = m[0] * m[6] * m[11] - m[0] * m[7] * m[10] - m[4] * m[2] * m[11] + m[4] * m[3] * m[10] + m[8] * m[2] * m[7] - m[8] * m[3] * m[6];
      inv[11] = -m[0] * m[5] * m[11] + m[0] * m[7] * m[9] + m[4] * m[1] * m[11] - m[4] * m[3] * m[9] - m[8] * m[1] * m[7] + m[8] * m[3] * m[5];
      inv[15] = m[0] * m[5] * m[10] - m[0] * m[6] * m[9] - m[4] * m[1] * m[10] + m[4] * m[2] * m[9] + m[8] * m[1] * m[6] - m[8] * m[2] * m[5];
      double det = m[0] * inv[0] + m[1] * inv[4] + m[2] * inv[8] + m[3] * inv[12];
      if (det == 0.0) {
         return identity();
      } else {
         for (int i = 0; i < 16; i++) {
            inv[i] /= det;
         }

         return inv;
      }
   }
}
