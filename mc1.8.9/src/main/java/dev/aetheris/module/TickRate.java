package dev.aetheris.module;

public final class TickRate {
   public static final double FULL = 20.0;
   public static final double UNKNOWN = -1.0;
   private static final long SECOND = 1000000000L;
   private static final int KEPT = 128;
   private final long[] ticks = new long[128];
   private final long[] nanos = new long[128];
   private int newest = -1;
   private int count;

   public void update(long worldTicks, long now) {
      if (this.count > 0) {
         long passed = worldTicks - this.ticks[this.newest];
         long time = now - this.nanos[this.newest];
         if (passed <= 0L || time < 0L || passed > 60.0 + 40.0 * time / 1.0E9) {
            this.clear();
         }
      }

      this.newest = (this.newest + 1) % 128;
      this.ticks[this.newest] = worldTicks;
      this.nanos[this.newest] = now;
      this.count = Math.min(128, this.count + 1);
   }

   public void clear() {
      this.count = 0;
   }

   public double get(long now, long span) {
      if (this.count >= 2 && now >= this.nanos[this.newest]) {
         int first = this.newest;
         int before = (this.newest + 128 - 1) % 128;

         for (int i = 1; i < this.count; i++) {
            int at = (this.newest + 128 - i) % 128;
            if (i > 1 && this.nanos[this.newest] - this.nanos[at] > span) {
               break;
            }

            first = at;
         }

         long passed = this.ticks[this.newest] - this.ticks[first];
         long time = Math.max(1L, this.nanos[this.newest] - this.nanos[first]);
         double rate = passed * 1.0E9 / time;
         double late = (passed + this.ticks[this.newest] - this.ticks[before]) * 1.0E9 / Math.max(1L, now - this.nanos[first]);
         return Math.min(20.0, Math.min(rate, late));
      } else {
         return -1.0;
      }
   }
}
