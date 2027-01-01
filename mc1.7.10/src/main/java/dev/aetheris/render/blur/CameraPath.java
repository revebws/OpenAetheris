package dev.aetheris.render.blur;

import java.util.Arrays;

public final class CameraPath {
   static final long SPACING_NS = 1000000L;
   public static final long WINDOW_NS = 16000000L;
   static final long GAP_NS = 250000000L;
   private static final int SIZE = 160;
   private static final double FASTEST = 100.0;
   private static final double FASTEST_AWAY = 40.0;
   private final long[] times = new long[160];
   private final double[][] views = new double[160][16];
   private final double[][] places = new double[160][3];
   private final double[] aways = new double[160];
   private int newest = -1;
   private int count;
   private Object world;
   private Object viewer;
   private int perspective;
   private int width;
   private int height;
   private long held = Long.MIN_VALUE;
   private final double[] early = new double[19];
   private final double[] late = new double[19];
   private double pace = 1.0;

   public void pace(double pace) {
      this.pace = pace;
   }

   public void cut() {
      this.count = 0;
      this.newest = -1;
   }

   public boolean scene(Object world, Object viewer, int perspective, int width, int height) {
      if (world == this.world && viewer == this.viewer && perspective == this.perspective && width == this.width && height == this.height) {
         return false;
      } else {
         this.world = world;
         this.viewer = viewer;
         this.perspective = perspective;
         this.width = width;
         this.height = height;
         this.cut();
         return true;
      }
   }

   public void moved(long tick) {
      this.held = tick;
      this.cut();
   }

   public boolean known() {
      return this.count > 1;
   }

   public void add(long now, double[] view, double x, double y, double z, double eyes, long tick) {
      if (this.held != Long.MIN_VALUE) {
         this.cut();
         if (tick != this.held) {
            this.held = Long.MIN_VALUE;
         }
      }

      double ex = view[4] * eyes + view[12];
      double ey = view[5] * eyes + view[13];
      double ez = view[6] * eyes + view[14];
      double away = Math.sqrt(ex * ex + ey * ey + ez * ez);
      if (this.count > 0) {
         double seconds = (now - this.times[this.newest]) / 1.0E9;
         double dx = x - this.places[this.newest][0];
         double dy = y - this.places[this.newest][1];
         double dz = z - this.places[this.newest][2];
         double step = Math.sqrt(dx * dx + dy * dy + dz * dz);
         double nearer = Math.abs(away - this.aways[this.newest]);
         if (now - this.times[this.newest] > 2.5E8 * this.pace
            || now < this.times[this.newest]
            || step > 0.25 && step > 100.0 * seconds
            || nearer > 0.25 && nearer > 40.0 * seconds) {
            this.cut();
         }
      }

      boolean again = this.count > 1 && now - this.times[(this.newest + 160 - 1) % 160] < 1000000L;
      if (!again) {
         this.newest = (this.newest + 1) % 160;
         this.count = Math.min(this.count + 1, 160);
      }

      this.times[this.newest] = now;
      System.arraycopy(view, 0, this.views[this.newest], 0, 16);
      this.aways[this.newest] = away;
      this.places[this.newest][0] = x;
      this.places[this.newest][1] = y;
      this.places[this.newest][2] = z;
   }

   public boolean earlier(long span, double turning, double moving, double[] view, double[] way) {
      return this.earlier(span, turning, moving, 0L, view, way);
   }

   public boolean earlier(long span, double turning, double moving, long known, double[] view, double[] way) {
      if (this.count < 2) {
         return false;
      } else {
         long now = this.times[this.newest];
         long window = Math.max(span, 16000000L);
         window = known > 0L ? Math.min(window, known) : window;
         this.mean(now - window / 2L, now, this.late);
         this.mean(now - window, now - window / 2L, this.early);
         double halves = span / (window / 2.0);

         for (int i = 0; i < 3; i++) {
            way[i] = (this.late[16 + i] - this.early[16 + i]) * halves * moving;
         }

         double[] a = Arrays.copyOf(this.early, 16);
         double[] b = Arrays.copyOf(this.late, 16);
         Reprojection.straighten(a);
         Reprojection.straighten(b);
         double[] back = Reprojection.power(Reprojection.multiply(a, Reprojection.invert(b)), halves * turning);
         System.arraycopy(Reprojection.multiply(back, this.views[this.newest]), 0, view, 0, 16);
         double turn = Math.abs(back[1]) + Math.abs(back[2]) + Math.abs(back[6]);
         double shift = Math.abs(back[12]) + Math.abs(back[13]) + Math.abs(back[14]) + Math.abs(way[0]) + Math.abs(way[1]) + Math.abs(way[2]);
         return turn > 1.0E-5 || shift > 1.0E-5;
      }
   }

   public double[] view() {
      return this.views[this.newest];
   }

   private void mean(long from, long to, double[] out) {
      Arrays.fill(out, 0.0);
      double total = 0.0;

      for (int back = 0; back < this.count - 1; back++) {
         int b = (this.newest + 160 - back) % 160;
         int a = (b + 160 - 1) % 160;
         long t0 = Math.max(from, this.times[a]);
         long t1 = Math.min(to, this.times[b]);
         if (t1 > t0) {
            double part = (t0 - this.times[a] + (t1 - this.times[a])) / 2.0 / (this.times[b] - this.times[a]);
            double weight = t1 - t0;

            for (int i = 0; i < 16; i++) {
               out[i] += (this.views[a][i] + (this.views[b][i] - this.views[a][i]) * part) * weight;
            }

            for (int i = 0; i < 3; i++) {
               out[16 + i] = out[16 + i] + (this.places[a][i] - this.places[this.newest][i] + (this.places[b][i] - this.places[a][i]) * part) * weight;
            }

            total += weight;
         }

         if (this.times[a] <= from) {
            break;
         }
      }

      int oldest = (this.newest + 160 - this.count + 1) % 160;
      if (this.times[oldest] > from) {
         double weight = Math.min(to, this.times[oldest]) - from;

         for (int i = 0; i < 16; i++) {
            out[i] += this.views[oldest][i] * weight;
         }

         for (int i = 0; i < 3; i++) {
            out[16 + i] = out[16 + i] + (this.places[oldest][i] - this.places[this.newest][i]) * weight;
         }

         total += weight;
      }

      for (int i = 0; i < 19; i++) {
         out[i] /= Math.max(total, 1.0);
      }
   }
}
