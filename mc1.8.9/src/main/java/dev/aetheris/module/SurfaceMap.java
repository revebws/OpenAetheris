package dev.aetheris.module;

import java.util.Arrays;

public final class SurfaceMap {
   public static final int CHUNKS = 32;
   public static final int SIZE = 512;
   public static final int NOTHING = 0;
   private static final int COLUMNS = 256;
   private static final int DEEPEST = 12;
   private final SurfaceMap.Place[] places = new SurfaceMap.Place[1024];

   public SurfaceMap() {
      for (int i = 0; i < this.places.length; i++) {
         this.places[i] = new SurfaceMap.Place();
      }
   }

   private SurfaceMap.Place place(int x, int z) {
      return this.places[(z & 31) * 32 + (x & 31)];
   }

   private SurfaceMap.Place find(int x, int z) {
      SurfaceMap.Place p = this.place(x, z);
      return p.used && p.x == x && p.z == z ? p : null;
   }

   public boolean has(int x, int z) {
      return this.find(x, z) != null;
   }

   public boolean follows(int x, int z) {
      SurfaceMap.Place p = this.find(x, z);
      return p != null && p.loaded;
   }

   public void left(int x, int z) {
      SurfaceMap.Place p = this.find(x, z);
      if (p != null) {
         p.loaded = false;
      }
   }

   public boolean free(int x, int z) {
      SurfaceMap.Place p = this.place(x, z);
      if (p.used && (p.x != x || p.z != z)) {
         p.used = false;
         p.changed = false;
         this.shadeAgain(p.x, p.z + 1);
         return true;
      } else {
         return false;
      }
   }

   public void take(int x, int z, SurfaceMap.Columns now) {
      this.free(x, z);
      SurfaceMap.Place p = this.place(x, z);
      p.x = x;
      p.z = z;
      p.used = true;
      p.loaded = true;
      p.changed = true;
      p.columns.take(now);
      this.shadeAgain(x, z + 1);
   }

   public void take(int x, int z, SurfaceMap.Columns now, int column) {
      SurfaceMap.Place p = this.find(x, z);
      if (p != null) {
         p.columns.take(now, column);
         p.changed = true;
         if (column >= 240) {
            this.shadeAgain(x, z + 1);
         }
      }
   }

   public int differing(int x, int z, SurfaceMap.Columns now, int[] out) {
      SurfaceMap.Place p = this.find(x, z);
      int n = 0;
      if (p != null) {
         for (int i = 0; i < 256; i++) {
            if (!p.columns.same(now, i)) {
               out[n++] = i;
            }
         }
      }

      return n;
   }

   private void shadeAgain(int x, int z) {
      SurfaceMap.Place p = this.find(x, z);
      if (p != null) {
         p.changed = true;
      }
   }

   public boolean changed(int x, int z) {
      SurfaceMap.Place p = this.find(x, z);
      return p != null && p.changed;
   }

   public void paint(int x, int z, int[] palette, int[] out) {
      SurfaceMap.Place p = this.find(x, z);
      if (p == null) {
         Arrays.fill(out, 0, 256, 0);
      } else {
         p.changed = false;
         SurfaceMap.Place north = this.find(x, z - 1);
         SurfaceMap.Columns c = p.columns;

         for (int i = 0; i < 256; i++) {
            int color = c.color[i] & 255;
            if (color == 0) {
               out[i] = 0;
            } else {
               int behind = c.height[i];
               if (i >= 16) {
                  behind = c.color[i - 16] == 0 ? behind : c.height[i - 16];
               } else if (north != null && north.columns.color[240 + i] != 0) {
                  behind = north.columns.height[240 + i];
               }

               out[i] = shade(palette[color], c.depth[i] > 0 ? water(c.depth[i]) : slope(c.height[i] - behind));
            }
         }
      }
   }

   static float slope(int step) {
      return 0.86F + Math.max(-3, Math.min(3, step)) * 0.045F;
   }

   static float water(int depth) {
      return 1.0F - Math.min(depth, 12) * 0.035F;
   }

   static int shade(int rgb, float light) {
      int r = Math.round((rgb >> 16 & 0xFF) * light);
      int g = Math.round((rgb >> 8 & 0xFF) * light);
      int b = Math.round((rgb & 0xFF) * light);
      return 0xFF000000 | r << 16 | g << 8 | b;
   }

   public int color(int x, int z) {
      SurfaceMap.Place p = this.find(x >> 4, z >> 4);
      return p == null ? 0 : p.columns.color[(z & 15) << 4 | x & 15] & 0xFF;
   }

   public void clear() {
      for (SurfaceMap.Place p : this.places) {
         p.used = p.loaded = p.changed = false;
      }
   }

   public static final class Columns {
      public final short[] height = new short[256];
      public final byte[] color = new byte[256];
      public final byte[] depth = new byte[256];

      void take(SurfaceMap.Columns from) {
         System.arraycopy(from.height, 0, this.height, 0, 256);
         System.arraycopy(from.color, 0, this.color, 0, 256);
         System.arraycopy(from.depth, 0, this.depth, 0, 256);
      }

      void take(SurfaceMap.Columns from, int i) {
         this.height[i] = from.height[i];
         this.color[i] = from.color[i];
         this.depth[i] = from.depth[i];
      }

      boolean same(SurfaceMap.Columns other, int i) {
         return this.height[i] == other.height[i] && this.color[i] == other.color[i] && this.depth[i] == other.depth[i];
      }
   }

   private static final class Place {
      int x;
      int z;
      boolean used;
      boolean loaded;
      boolean changed;
      final SurfaceMap.Columns columns = new SurfaceMap.Columns();
   }
}
