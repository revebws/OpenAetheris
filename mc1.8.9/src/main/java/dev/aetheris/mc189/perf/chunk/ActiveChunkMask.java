package dev.aetheris.mc189.perf.chunk;

import java.util.Arrays;

public final class ActiveChunkMask {
   private final long[] seen = new long[256];
   private int originX;
   private int originZ;
   private int cells;
   private boolean exact;

   public void begin(int x, int z) {
      this.originX = x - 64;
      this.originZ = z - 64;
      Arrays.fill(this.seen, 0L);
      this.cells = 0;
      this.exact = true;
   }

   public boolean holds(int count) {
      return this.exact && this.cells == count;
   }

   public boolean sameWindow(ActiveChunkMask o) {
      return this.originX == o.originX && this.originZ == o.originZ;
   }

   public void window(ActiveChunkMask o) {
      this.originX = o.originX;
      this.originZ = o.originZ;
      this.wipe();
   }

   public void wipe() {
      Arrays.fill(this.seen, 0L);
   }

   public void mark(int x, int z) {
      int dz = z - this.originZ;
      this.seen[x - this.originX + (dz >> 6 << 7)] = this.seen[x - this.originX + (dz >> 6 << 7)] | 1L << dz;
   }

   public boolean has(int x, int z) {
      int dz = z - this.originZ;
      return (this.seen[x - this.originX + (dz >> 6 << 7)] >>> dz & 1L) != 0L;
   }

   public void retain(ActiveChunkMask o) {
      for (int i = 0; i < 256; i++) {
         this.seen[i] = this.seen[i] & o.seen[i];
      }
   }

   public void gone(ActiveChunkMask now, ActiveChunkMask.Sink sink) {
      for (int i = 0; i < 256; i++) {
         for (long left = this.seen[i] & ~now.seen[i]; left != 0L; left &= left - 1L) {
            sink.add(this.originX + (i & 127), this.originZ + (i >> 7 << 6) + Long.numberOfTrailingZeros(left));
         }
      }
   }

   public void include(int x, int z, int radius, ActiveChunkMask.Sink sink) {
      int col = x - this.originX - radius;
      int first = z - this.originZ - radius;
      int last = first + 2 * radius;
      if (col >= 0 && col + 2 * radius < 128 && first >= 0 && last < 128) {
         long lo = first >= 64 ? 0L : -1L << first & -1L >>> 63 - Math.min(63, last);
         long hi = last < 64 ? 0L : -1L << Math.max(0, first - 64) & -1L >>> 127 - last;

         for (int i = col; i <= col + 2 * radius; i++) {
            this.emit(i, this.originZ, lo, sink);
            this.emit(i + 128, this.originZ + 64, hi, sink);
         }
      } else {
         this.exact = false;

         for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
               sink.add(x + dx, z + dz);
            }
         }
      }
   }

   private void emit(int i, int z, long mask, ActiveChunkMask.Sink sink) {
      long fresh = mask & ~this.seen[i];
      if (fresh != 0L) {
         this.seen[i] = this.seen[i] | mask;

         for (this.cells = this.cells + Long.bitCount(fresh); fresh != 0L; fresh &= fresh - 1L) {
            sink.add(this.originX + (i & 127), z + Long.numberOfTrailingZeros(fresh));
         }
      }
   }

   @FunctionalInterface
   public interface Sink {
      void add(int var1, int var2);
   }
}
