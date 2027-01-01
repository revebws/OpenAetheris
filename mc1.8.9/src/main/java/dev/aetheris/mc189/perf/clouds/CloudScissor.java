package dev.aetheris.mc189.perf.clouds;

final class CloudScissor {
   static final int SLACK = 2;
   private static final double W_MIN = 0.001;
   private static final double[] mvp = new double[16];
   private static final double[] in = new double[24];
   private static final double[] out = new double[24];

   private CloudScissor() {
   }

   static void matrices(float[] projection, float[] modelview) {
      for (int c = 0; c < 4; c++) {
         for (int r = 0; r < 4; r++) {
            double v = 0.0;

            for (int k = 0; k < 4; k++) {
               v += (double)projection[k * 4 + r] * modelview[c * 4 + k];
            }

            mvp[c * 4 + r] = v;
         }
      }
   }

   static boolean box(double x0, double y0, double z0, double x1, double y1, double z1, double x2, double y2, double z2, int[] viewport, int[] box, int at) {
      double x3 = x1 + x2 - x0;
      double y3 = y1 + y2 - y0;
      double z3 = z1 + z2 - z0;
      clip(0, x0, y0, z0);
      clip(1, x1, y1, z1);
      clip(2, x3, y3, z3);
      clip(3, x2, y2, z2);
      int n = 0;

      for (int i = 0; i < 4; i++) {
         int j = i + 1 & 3;
         double wi = in[i * 4 + 3];
         double wj = in[j * 4 + 3];
         boolean insideI = wi >= 0.001;
         boolean insideJ = wj >= 0.001;
         if (insideI) {
            System.arraycopy(in, i * 4, out, n * 4, 4);
            n++;
         }

         if (insideI != insideJ) {
            double t = (0.001 - wi) / (wj - wi);

            for (int k = 0; k < 4; k++) {
               out[n * 4 + k] = in[i * 4 + k] + t * (in[j * 4 + k] - in[i * 4 + k]);
            }

            n++;
         }
      }

      if (n == 0) {
         return false;
      } else {
         double minX = Double.POSITIVE_INFINITY;
         double minY = Double.POSITIVE_INFINITY;
         double maxX = Double.NEGATIVE_INFINITY;
         double maxY = Double.NEGATIVE_INFINITY;

         for (int i = 0; i < n; i++) {
            double w = out[i * 4 + 3];
            double sx = viewport[0] + (out[i * 4] / w + 1.0) * 0.5 * viewport[2];
            double sy = viewport[1] + (out[i * 4 + 1] / w + 1.0) * 0.5 * viewport[3];
            minX = Math.min(minX, sx);
            minY = Math.min(minY, sy);
            maxX = Math.max(maxX, sx);
            maxY = Math.max(maxY, sy);
         }

         double vx0 = viewport[0];
         double vy0 = viewport[1];
         double vx1 = (double)viewport[0] + viewport[2];
         double vy1 = (double)viewport[1] + viewport[3];
         int bx0 = (int)Math.max(vx0, Math.floor(Math.max(minX, vx0 - 8.0)) - 2.0);
         int by0 = (int)Math.max(vy0, Math.floor(Math.max(minY, vy0 - 8.0)) - 2.0);
         int bx1 = (int)Math.min(vx1, Math.ceil(Math.min(maxX, vx1 + 8.0)) + 2.0);
         int by1 = (int)Math.min(vy1, Math.ceil(Math.min(maxY, vy1 + 8.0)) + 2.0);
         if (bx0 < bx1 && by0 < by1) {
            box[at] = bx0;
            box[at + 1] = by0;
            box[at + 2] = bx1;
            box[at + 3] = by1;
            return true;
         } else {
            return false;
         }
      }
   }

   private static void clip(int i, double x, double y, double z) {
      for (int r = 0; r < 4; r++) {
         in[i * 4 + r] = mvp[r] * x + mvp[4 + r] * y + mvp[8 + r] * z + mvp[12 + r];
      }
   }

   static boolean overlap(int[] box, int a, int b) {
      return box[a] < box[b + 2] && box[b] < box[a + 2] && box[a + 1] < box[b + 3] && box[b + 1] < box[a + 3];
   }
}
