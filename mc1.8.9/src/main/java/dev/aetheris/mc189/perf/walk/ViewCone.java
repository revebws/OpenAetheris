package dev.aetheris.mc189.perf.walk;

import java.util.Locale;

final class ViewCone {
   private static final int SIDES = 4;
   private static final int NEAR = 5;
   static final double GUARD = 3.0;
   static final double ROOM = 1.0;
   static final double BASE = Math.toRadians(1.5);
   static final double AHEAD = 0.04;
   static final double MOST = Math.toRadians(15.0);
   private static final double SPARE = Math.toRadians(5.0);
   private static final double MEAN = 0.03;
   private static final int[] EDGES = new int[]{0, 1, 2, 3, 0, 2, 1, 3};
   private final double[] n = new double[12];
   private final double[] edge = new double[12];
   private double eyeX;
   private double eyeY;
   private double eyeZ;
   private double fx;
   private double fy;
   private double fz;
   private boolean read;
   private final double[] speed = new double[12];
   private final double[] before = new double[12];
   private boolean had;
   private long readNanos;
   final double[] side = new double[16];
   double ox;
   double oy;
   double oz;
   private boolean open;

   boolean look(float[][] planes, double x, double y, double z, long now) {
      this.read = false;

      for (int i = 0; i < 4; i++) {
         for (int k = 0; k < 3; k++) {
            this.n[3 * i + k] = planes[i][k];
         }
      }

      if (this.edge(0, 0, 2) && this.edge(1, 0, 3) && this.edge(2, 1, 2) && this.edge(3, 1, 3)) {
         double ax = this.n[4] * this.n[8] - this.n[5] * this.n[7];
         double ay = this.n[5] * this.n[6] - this.n[3] * this.n[8];
         double az = this.n[3] * this.n[7] - this.n[4] * this.n[6];
         double bx = this.n[7] * this.n[2] - this.n[8] * this.n[1];
         double by = this.n[8] * this.n[0] - this.n[6] * this.n[2];
         double bz = this.n[6] * this.n[1] - this.n[7] * this.n[0];
         double cx = this.n[1] * this.n[5] - this.n[2] * this.n[4];
         double cy = this.n[2] * this.n[3] - this.n[0] * this.n[5];
         double cz = this.n[0] * this.n[4] - this.n[1] * this.n[3];
         double det = this.n[0] * ax + this.n[1] * ay + this.n[2] * az;
         double d0 = planes[0][3];
         double d1 = planes[1][3];
         double d2 = planes[2][3];
         double ex = -(d0 * ax + d1 * bx + d2 * cx) / det;
         double ey = -(d0 * ay + d1 * by + d2 * cy) / det;
         double ez = -(d0 * az + d1 * bz + d2 * cz) / det;
         double off = this.n[9] * ex + this.n[10] * ey + this.n[11] * ez + planes[3][3];
         if (Math.abs(off) < 0.1 && Math.abs(ex) + Math.abs(ey) + Math.abs(ez) < 1024.0) {
            double dt = (now - this.readNanos) * 1.0E-9;
            boolean goesOn = this.had && dt >= 0.0 && dt < 0.25;
            double part = 1.0 / (0.03 + dt);

            for (int i = 0; i < 12; i++) {
               this.speed[i] = goesOn ? (this.speed[i] * 0.03 + this.edge[i] - this.before[i]) * part : 0.0;
               this.before[i] = this.edge[i];
            }

            this.had = true;
            this.readNanos = now;
            this.fx = planes[5][0];
            this.fy = planes[5][1];
            this.fz = planes[5][2];
            this.eyeX = x + ex;
            this.eyeY = y + ey;
            this.eyeZ = z + ez;
            this.read = true;
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private boolean edge(int at, int a, int b) {
      int i = 3 * a;
      int j = 3 * b;
      double x = this.n[i + 1] * this.n[j + 2] - this.n[i + 2] * this.n[j + 1];
      double y = this.n[i + 2] * this.n[j] - this.n[i] * this.n[j + 2];
      double z = this.n[i] * this.n[j + 1] - this.n[i + 1] * this.n[j];
      double length = Math.sqrt(x * x + y * y + z * z);
      double toA = this.dot(3 * (a ^ 1), x, y, z);
      double toB = this.dot(3 * (b ^ 1), x, y, z);
      double least = 1.0E-4 * length;
      if (length > 1.0E-4 && (toA > least && toB > least || toA < -least && toB < -least)) {
         double s = (toA > 0.0 ? 1.0 : -1.0) / length;
         this.edge[3 * at] = x * s;
         this.edge[3 * at + 1] = y * s;
         this.edge[3 * at + 2] = z * s;
         return true;
      } else {
         return false;
      }
   }

   String eye() {
      return String.format(Locale.ROOT, "%.2f %.2f %.2f, looks %.3f %.3f %.3f", this.eyeX, this.eyeY, this.eyeZ, this.fx, this.fy, this.fz);
   }

   private double dot(int at, double x, double y, double z) {
      return this.n[at] * x + this.n[at + 1] * y + this.n[at + 2] * z;
   }

   boolean open() {
      this.open = false;
      if (!this.read) {
         return false;
      } else {
         this.ox = Math.floor(this.eyeX);
         this.oy = Math.floor(this.eyeY);
         this.oz = Math.floor(this.eyeZ);

         for (int i = 0; i < 4; i++) {
            int at = 3 * i;
            double nx = this.n[at];
            double ny = this.n[at + 1];
            double nz = this.n[at + 2];
            double c = Math.max(-1.0, Math.min(1.0, nx * this.fx + ny * this.fy + nz * this.fz));
            double in = Math.max(1.0E-6, Math.sqrt(1.0 - c * c));
            double ux = (this.fx - c * nx) / in;
            double uy = (this.fy - c * ny) / in;
            double uz = (this.fz - c * nz) / in;
            double over = 0.0;

            for (int k = 2 * i; k < 2 * i + 2; k++) {
               int e = 3 * EDGES[k];
               double out = -(nx * this.speed[e] + ny * this.speed[e + 1] + nz * this.speed[e + 2]) * 0.04;
               over = Math.max(over, Math.atan2(out, Math.max(0.05, ux * this.edge[e] + uy * this.edge[e + 1] + uz * this.edge[e + 2])));
            }

            double wide = Math.max(0.0, Math.min(Math.min(MOST, BASE + over), Math.acos(c) - SPARE));
            double cos = Math.cos(wide);
            double sin = Math.sin(wide);
            double sx = cos * nx + sin * ux;
            double sy = cos * ny + sin * uy;
            double sz = cos * nz + sin * uz;
            int to = 4 * i;
            this.side[to] = sx;
            this.side[to + 1] = sy;
            this.side[to + 2] = sz;
            this.side[to + 3] = 4.0 - (sx * (this.eyeX - this.ox) + sy * (this.eyeY - this.oy) + sz * (this.eyeZ - this.oz));
         }

         this.open = true;
         return true;
      }
   }

   boolean holds() {
      if (this.read && this.open) {
         double ex = this.eyeX - this.ox;
         double ey = this.eyeY - this.oy;
         double ez = this.eyeZ - this.oz;

         for (int i = 0; i < 16; i += 4) {
            double x = this.side[i];
            double y = this.side[i + 1];
            double z = this.side[i + 2];
            if (x * ex + y * ey + z * ez + this.side[i + 3] < 3.0) {
               return false;
            }

            for (int e = 0; e < 12; e += 3) {
               if (x * this.edge[e] + y * this.edge[e + 1] + z * this.edge[e + 2] < 0.0) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   boolean touches(double x, double y, double z, double size) {
      double[] a = new double[]{x - this.eyeX, y - this.eyeY, z - this.eyeZ};

      for (int i = 0; i < 12; i += 3) {
         if (this.apart(a, size, this.n[i], this.n[i + 1], this.n[i + 2])) {
            return false;
         }
      }

      for (int k = 0; k < 3; k++) {
         if (this.apart(a, size, k == 0 ? 1.0 : 0.0, k == 1 ? 1.0 : 0.0, k == 2 ? 1.0 : 0.0)) {
            return false;
         }

         for (int e = 0; e < 12; e += 3) {
            double u = this.edge[e];
            double v = this.edge[e + 1];
            double w = this.edge[e + 2];
            if (k == 0 ? this.apart(a, size, 0.0, w, -v) : (k == 1 ? this.apart(a, size, -w, 0.0, u) : this.apart(a, size, v, -u, 0.0))) {
               return false;
            }
         }
      }

      return true;
   }

   private boolean apart(double[] a, double size, double nx, double ny, double nz) {
      boolean up = true;
      boolean down = true;

      for (int e = 0; e < 12; e += 3) {
         double d = nx * this.edge[e] + ny * this.edge[e + 1] + nz * this.edge[e + 2];
         up &= d >= -1.0E-9;
         down &= d <= 1.0E-9;
      }

      double at = nx * a[0] + ny * a[1] + nz * a[2];
      double most = at + size * (Math.max(nx, 0.0) + Math.max(ny, 0.0) + Math.max(nz, 0.0));
      double least = at + size * (Math.min(nx, 0.0) + Math.min(ny, 0.0) + Math.min(nz, 0.0));
      return up && most < 0.0 || down && least > 0.0;
   }

   void forget() {
      this.read = false;
      this.open = false;
      this.had = false;
   }
}
