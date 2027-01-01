package dev.aetheris.mc189.shaders;

public final class PackClock {
   public static final int PLAYING = 0;
   public static final double NOMINAL = 0.016666666666666666;
   private static final int FRAMES = 720720;
   private boolean started;
   private int run;
   private long last;
   private int nextFrame;
   public double frameTime;
   public double seconds;
   public int frame;
   public boolean fresh = true;
   public boolean again;

   public void next(long nanos, int run, boolean hold) {
      boolean jump = !this.started || run != this.run;
      boolean same = !jump && nanos == this.last;
      this.again = same && hold;
      if (!this.again) {
         this.fresh = jump;
         if (jump) {
            this.frameTime = run == 0 ? 0.0 : 0.016666666666666666;
         } else if (!same) {
            this.frameTime = Math.max(0L, nanos - this.last) / 1.0E9;
         }

         this.started = true;
         this.run = run;
         this.last = nanos;
         this.seconds = nanos / 1.0E9;
         this.frame = this.nextFrame;
         this.nextFrame = (this.nextFrame + 1) % 720720;
      }
   }

   void frozen() {
      this.fresh = false;
      this.again = false;
      this.frameTime = 0.0;
   }

   boolean started() {
      return this.started;
   }

   public double counter() {
      return this.seconds % 3600.0;
   }
}
