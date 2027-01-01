package dev.aetheris.bench;

import java.util.Arrays;

public final class FrameStats {
   private final long[] durations;
   private int count;
   private int dropped;

   public FrameStats(int capacity) {
      this.durations = new long[capacity];
   }

   public void record(long frameNanos) {
      if (this.count < this.durations.length) {
         this.durations[this.count++] = frameNanos;
      } else {
         this.dropped++;
      }
   }

   public int getCount() {
      return this.count;
   }

   public int getDropped() {
      return this.dropped;
   }

   public void clear() {
      this.count = 0;
      this.dropped = 0;
   }

   public FrameStats.Summary summarize() {
      return summarize(Arrays.copyOf(this.durations, this.count));
   }

   public static FrameStats.Summary summarize(long[] d) {
      int n = d.length;
      if (n == 0) {
         return new FrameStats.Summary(0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0);
      } else {
         Arrays.sort(d);
         long total = 0L;

         for (long v : d) {
            total += v;
         }

         double avgFps = total > 0L ? n * 1.0E9 / total : 0.0;
         return new FrameStats.Summary(
            n,
            total / 1.0E9,
            avgFps,
            lowFps(d, 0.01),
            lowFps(d, 0.001),
            d[0] / 1000000.0,
            d[n - 1] / 1000000.0,
            percentileNanos(d, 0.5) / 1000000.0,
            percentileNanos(d, 0.95) / 1000000.0,
            percentileNanos(d, 0.99) / 1000000.0,
            percentileNanos(d, 0.999) / 1000000.0
         );
      }
   }

   static double lowFps(long[] sorted, double fraction) {
      int n = sorted.length;
      int k = Math.max(1, (int)Math.ceil(n * fraction));
      long sum = 0L;

      for (int i = n - k; i < n; i++) {
         sum += sorted[i];
      }

      return sum > 0L ? k * 1.0E9 / sum : 0.0;
   }

   static long percentileNanos(long[] sorted, double p) {
      int n = sorted.length;
      int rank = (int)Math.ceil(p * n);
      int idx = Math.max(0, Math.min(n - 1, rank - 1));
      return sorted[idx];
   }

   public static final class Summary {
      public final int frames;
      public final double totalSeconds;
      public final double avgFps;
      public final double low1Fps;
      public final double low01Fps;
      public final double minFrameMs;
      public final double maxFrameMs;
      public final double p50Ms;
      public final double p95Ms;
      public final double p99Ms;
      public final double p999Ms;

      Summary(
         int frames,
         double totalSeconds,
         double avgFps,
         double low1Fps,
         double low01Fps,
         double minFrameMs,
         double maxFrameMs,
         double p50Ms,
         double p95Ms,
         double p99Ms,
         double p999Ms
      ) {
         this.frames = frames;
         this.totalSeconds = totalSeconds;
         this.avgFps = avgFps;
         this.low1Fps = low1Fps;
         this.low01Fps = low01Fps;
         this.minFrameMs = minFrameMs;
         this.maxFrameMs = maxFrameMs;
         this.p50Ms = p50Ms;
         this.p95Ms = p95Ms;
         this.p99Ms = p99Ms;
         this.p999Ms = p999Ms;
      }
   }
}
