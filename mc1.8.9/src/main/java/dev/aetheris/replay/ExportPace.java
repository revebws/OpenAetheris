package dev.aetheris.replay;

import java.util.Locale;

public final class ExportPace {
   private static final long WINDOW = 4000000000L;
   private static final int LEAST = 4;
   private static final long SPEED_AFTER = 500000000L;
   private static final int SPEED_FRAMES = 2;
   private static final long LEFT_AFTER = 3000000000L;
   private static final double STEADY = 1.3;
   private static final double UNSTEADY = 2.0;
   private static final long APART = 50000000L;
   private static final int MARKS = 256;
   private final int total;
   private final int fps;
   private final long asked;
   private final long[] markAt = new long[256];
   private final int[] markFrames = new int[256];
   private int marks;
   private int frames;
   private long begun = -1L;
   private long last;
   private long counted;
   private int before;
   private boolean held;
   private long heldAt;
   private long away;
   private boolean steady;

   public ExportPace(int total, int fps, long now) {
      this.total = total;
      this.fps = fps;
      this.asked = now;
   }

   private long clock(long now) {
      return (this.held ? this.heldAt : now) - this.asked - this.away;
   }

   public void begin(long now) {
      this.go(now);
      this.begun = this.clock(now);
      this.frames = 0;
      this.anew(now);
   }

   public void anew(long now) {
      this.counted = this.last = this.clock(now);
      this.before = this.frames;
      this.marks = 0;
      this.mark();
   }

   public void frame(long now) {
      this.frames++;
      this.last = this.clock(now);
      if (this.last - this.markAt[(this.marks - 1) % 256] >= 50000000L) {
         this.mark();
      }
   }

   private void mark() {
      this.markAt[this.marks % 256] = this.last;
      this.markFrames[this.marks % 256] = this.frames;
      this.marks++;
   }

   public void hold(long now) {
      if (!this.held) {
         this.heldAt = now;
         this.held = true;
      }
   }

   public void go(long now) {
      if (this.held) {
         this.held = false;
         this.away = this.away + Math.max(0L, now - this.heldAt);
      }
   }

   private int from() {
      int oldest = Math.max(0, this.marks - 256);

      for (int i = this.marks - 1; i > oldest; i--) {
         if (this.last - this.markAt[i % 256] >= 4000000000L && this.frames - this.markFrames[i % 256] >= 4) {
            return i;
         }
      }

      return oldest;
   }

   public double speed(long now) {
      if (this.begun >= 0L && this.frames - this.before >= 2 && this.clock(now) - this.counted >= 500000000L) {
         int i = this.from() % 256;
         int n = this.frames - this.markFrames[i];
         long time = this.last - this.markAt[i];
         return n > 0 && time > 0L ? Math.min(n * 1.0E9 / time, (n + 1) * 1.0E9 / Math.max(1L, this.clock(now) - this.markAt[i])) : 0.0;
      } else {
         return 0.0;
      }
   }

   public double times(double speed) {
      return speed / this.fps;
   }

   public long left(long now) {
      double speed = this.speed(now);
      this.steady = speed > 0.0 && this.clock(now) - this.counted >= 3000000000L && this.spread(speed) <= (this.steady ? 2.0 : 1.3);
      return this.steady ? (long)((this.total - this.frames) / speed * 1.0E9) : -1L;
   }

   private double spread(double speed) {
      int first = this.from();
      long start = this.markAt[first % 256];
      long middle = start + (this.last - start) / 2L;
      int m = first;

      while (m < this.marks - 1 && this.markAt[m % 256] < middle) {
         m++;
      }

      long t1 = this.markAt[m % 256] - start;
      long t2 = this.last - this.markAt[m % 256];
      int n1 = this.markFrames[m % 256] - this.markFrames[first % 256];
      int n2 = this.frames - this.markFrames[m % 256];
      if (t1 > 0L && t2 > 0L && n1 > 0 && n2 > 0) {
         double a = n1 * 1.0E9 / t1;
         double b = n2 * 1.0E9 / t2;
         double whole = (n1 + n2) * 1.0E9 / (t1 + t2);
         return Math.max(Math.max(a, b) / Math.min(a, b), whole / speed);
      } else {
         return Double.MAX_VALUE;
      }
   }

   public long took(long now) {
      return this.clock(now);
   }

   public long since(long now) {
      return this.begun < 0L ? 0L : this.clock(now) - this.begun;
   }

   public double average(long now) {
      long time = this.since(now);
      return time <= 0L ? 0.0 : this.frames * 1.0E9 / time;
   }

   public String line(long now) {
      double speed = this.speed(now);
      if (speed <= 0.0) {
         return "";
      } else {
         long left = this.left(now);
         return speed(speed) + ", " + number(this.times(speed)) + "x" + (left < 0L ? "" : ", " + remaining(left));
      }
   }

   public static String speed(double framesPerSecond) {
      return number(framesPerSecond) + " frames/s";
   }

   private static String number(double v) {
      if (v >= 10.0) {
         return String.valueOf((long)v);
      } else {
         int digits = v >= 0.1 ? 1 : (v >= 0.01 ? 2 : 3);
         double unit = Math.pow(10.0, digits);
         return String.format(Locale.ROOT, "%." + digits + "f", Math.floor(v * unit + 1.0E-9) / unit);
      }
   }

   static String remaining(long nanos) {
      long s = (nanos + 999999999L) / 1000000000L;
      if (s < 10L) {
         return "a few seconds left";
      } else if (s <= 55L) {
         return "about " + (s + 4L) / 5L * 5L + " s left";
      } else {
         long min = Math.max(1L, Math.round(s / 60.0));
         if (min < 60L) {
            return "about " + min + " min left";
         } else {
            min = Math.round(s / 300.0) * 5L;
            return "about " + min / 60L + " h" + (min % 60L == 0L ? "" : " " + min % 60L + " min") + " left";
         }
      }
   }

   public static String time(long nanos) {
      long s = Math.max(1L, Math.round(nanos / 1.0E9));
      if (s < 60L) {
         return s + " s";
      } else {
         long min = s / 60L;
         return min < 60L ? min + " min" + (s % 60L == 0L ? "" : " " + s % 60L + " s") : min / 60L + " h" + (min % 60L == 0L ? "" : " " + min % 60L + " min");
      }
   }
}
