package dev.aetheris.replay;

public record ExportTimes(long start, double speed, int fps, int samples, float shutter) {
   private static final long WARM_STEP = 50000000L;
   private static final int LAST = 10;

   public int frames(long end) {
      return (int)Math.max(1.0, Math.ceil((end - this.start) / this.speed * this.fps / 1.0E9));
   }

   public long at(int frame, int sub) {
      double f = frame + (this.samples > 1 ? sub * this.shutter / this.samples : 0.0);
      return this.start + (long)(f * this.speed * 1.0E9 / this.fps);
   }

   public long before(int left) {
      long step = (long)(this.speed * 1.0E9 / this.fps / this.samples);
      return Math.min(left, 10) * step + Math.max(0, left - 10) * 50000000L;
   }

   public long sound(long time) {
      return Math.round((time - this.start) / this.speed / 1.0E9 * 48000.0);
   }

   public long sound(int frame) {
      return Math.round(frame * 48000.0 / this.fps);
   }
}
