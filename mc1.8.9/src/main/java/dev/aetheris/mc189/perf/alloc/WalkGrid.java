package dev.aetheris.mc189.perf.alloc;

public final class WalkGrid {
   private int centerX;
   private int centerZ;
   private int radius = -1;
   private int span;
   private int[] columns;
   private int[] rows;

   public int slot(int cx, int cz, int distance, int x, int y, int z) {
      int width = distance << 5;
      int dx = x - cx + (distance << 4);
      int dz = z - cz + (distance << 4);
      if ((dx | dz | y) >= 0 && dx <= width && dz <= width && y < 256) {
         if (cx != this.centerX || cz != this.centerZ || distance != this.radius) {
            this.reset(cx, cz, distance);
         }

         return this.rows[dz >> 4] + (y >> 4) * this.span + this.columns[dx >> 4];
      } else {
         return -1;
      }
   }

   private void reset(int cx, int cz, int distance) {
      if (this.radius != distance) {
         this.radius = distance;
         this.span = distance * 2 + 1;
         this.columns = new int[this.span];
         this.rows = new int[this.span];
      }

      this.centerX = cx;
      this.centerZ = cz;
      int left = (cx + 15 >> 4) - distance;
      int near = (cz + 15 >> 4) - distance;

      for (int i = 0; i < this.span; i++) {
         this.columns[i] = Math.floorMod(left + i, this.span);
         this.rows[i] = Math.floorMod(near + i, this.span) * 16 * this.span;
      }
   }
}
