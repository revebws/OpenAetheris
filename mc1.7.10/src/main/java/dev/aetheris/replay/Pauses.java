package dev.aetheris.replay;

import java.util.Arrays;

final class Pauses {
   private static final long TICK = 50000000L;
   private static final long STANDS = 150000000L;
   private long[] spans = new long[4];
   private int count;
   private long lastTick;
   private boolean any;
   private boolean paused;

   void frame(long time, boolean ticked) {
      if (!ticked && this.any) {
         if (!this.paused && time - this.lastTick > 150000000L) {
            this.add(this.lastTick + 50000000L);
            this.paused = true;
         }
      } else {
         if (this.paused) {
            this.add(time);
            this.paused = false;
         }

         this.any = true;
         this.lastTick = time;
      }
   }

   private void add(long time) {
      if (this.count == this.spans.length) {
         this.spans = Arrays.copyOf(this.spans, this.count * 2);
      }

      this.spans[this.count++] = time;
   }

   long until(long time) {
      long sum = 0L;

      for (int i = 0; i < this.count && this.spans[i] < time; i += 2) {
         sum += (i + 1 < this.count ? Math.min(this.spans[i + 1], time) : time) - this.spans[i];
      }

      return sum;
   }
}
