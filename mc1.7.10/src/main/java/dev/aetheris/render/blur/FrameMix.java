package dev.aetheris.render.blur;

import java.util.Arrays;

public final class FrameMix {
   public static final int SLOTS = 6;
   static final int ADDS = 8;
   private static final double FADED = 3.0;
   private static final long GAP_NS = 250000000L;
   private final long[] from = new long[6];
   private final long[] to = new long[6];
   private long openFrom;
   private long last;
   private int next;
   private boolean running;
   public boolean fresh;
   public boolean add;
   public long way;
   public boolean keep;
   public int slot;
   public float open;
   public final float[] kept = new float[6];
   private double pace = 1.0;

   public void pace(double pace) {
      this.pace = pace;
   }

   public void cut() {
      this.running = false;
   }

   public void frame(long now, long length, boolean fading) {
      this.fresh = !this.running || now - this.last > 2.5E8 * this.pace || now < this.last;
      if (this.fresh) {
         for (int i = 0; i < 6; i++) {
            this.from[i] = this.to[i] = Long.MIN_VALUE;
         }

         this.openFrom = now;
         this.next = 0;
         this.running = true;
      }

      double reach = length * (fading ? 3.0 : 1.0);
      this.add = this.fresh || (now - this.last) * 48.0 >= reach;
      if (this.add) {
         this.way = this.fresh ? 0L : now - this.last;
         this.last = now;
      } else {
         now = this.last;
      }

      double sum = 0.0;
      double[] w = new double[6];

      for (int i = 0; i < 6; i++) {
         w[i] = this.from[i] == Long.MIN_VALUE ? 0.0 : covered(now - this.to[i], now - this.from[i], length, fading);
         sum += w[i];
      }

      double o = covered(0L, now - this.openFrom, length, fading);
      sum += o;
      if (sum <= 0.0) {
         this.open = this.add ? 1.0F : 0.0F;
         Arrays.fill(this.kept, 0.0F);
         if (!this.add) {
            this.kept[(this.next + 6 - 1) % 6] = 1.0F;
         }
      } else {
         this.open = (float)(o / sum);

         for (int i = 0; i < 6; i++) {
            this.kept[i] = (float)(w[i] / sum);
         }
      }

      this.slot = this.next;
      this.keep = this.fresh || this.add && (now - this.openFrom) * 6.0 >= reach;
      if (this.keep) {
         this.from[this.next] = this.openFrom;
         this.to[this.next] = now;
         this.openFrom = now;
         this.next = (this.next + 1) % 6;
      }
   }

   private static double covered(long young, long old, long length, boolean fading) {
      if (fading) {
         double end = length * 3.0;
         return young >= end ? 0.0 : length * (Math.exp((double)(-young) / length) - Math.exp(-Math.min((double)old, end) / length));
      } else {
         return Math.max(0L, Math.min(old, length) - Math.min(young, length));
      }
   }
}
