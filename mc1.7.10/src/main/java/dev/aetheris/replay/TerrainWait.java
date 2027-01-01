package dev.aetheris.replay;

public final class TerrainWait {
   public static final long RENDER = 250000000L;
   static final long MOMENT = 10000000000L;
   static final long ALL = 60000000000L;
   private final long render;
   private final long limit;
   private long moment;
   private long all;

   public TerrainWait(long video, long render) {
      this.render = render;
      this.limit = 60000000000L + video;
   }

   public long left() {
      return Math.max(0L, Math.min(this.render, Math.min(10000000000L - this.moment, this.limit - this.all)));
   }

   public void waited(long time) {
      this.moment += time;
      this.all += time;
   }

   public void next() {
      this.moment = 0L;
   }

   public long moment() {
      return this.moment;
   }

   public long all() {
      return this.all;
   }

   public boolean over() {
      return this.all >= this.limit;
   }
}
