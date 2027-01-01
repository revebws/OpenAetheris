package dev.aetheris.mc189.gui.gfx;

import java.util.HashMap;
import java.util.Map;

final class Masks {
   private static final int SS = 8;
   private final Atlas atlas;
   private final Map<Long, Integer> cache = new HashMap<>();
   private int generation;

   Masks(Atlas atlas) {
      this.atlas = atlas;
      this.generation = atlas.generation();
   }

   private Integer cached(long key) {
      if (this.generation != this.atlas.generation()) {
         this.generation = this.atlas.generation();
         this.cache.clear();
      }

      return this.cache.get(key);
   }

   int corner(int r) {
      long key = 1099511627776L | r;
      Integer at = this.cached(key);
      if (at != null) {
         return at;
      } else {
         byte[] a = new byte[r * r];

         for (int y = 0; y < r; y++) {
            for (int x = 0; x < r; x++) {
               a[y * r + x] = (byte)Math.round(255.0F * disk(x, y, r, r, r));
            }
         }

         return this.put(key, r, r, a);
      }
   }

   int ring(int r, int t) {
      long key = 2199023255552L | (long)r << 16 | t;
      Integer at = this.cached(key);
      if (at != null) {
         return at;
      } else {
         byte[] a = new byte[r * r];
         int inner = r - t;

         for (int y = 0; y < r; y++) {
            for (int x = 0; x < r; x++) {
               float outer = disk(x, y, r, r, r);
               float in;
               if (inner > 0) {
                  in = disk(x, y, r, r, inner) * insideFrom(x, y, t);
               } else {
                  in = insideFrom(x, y, t);
               }

               a[y * r + x] = (byte)Math.round(255.0F * Math.max(0.0F, outer - in));
            }
         }

         return this.put(key, r, r, a);
      }
   }

   int shadow(int r, int sigma) {
      long key = 3298534883328L | (long)r << 16 | sigma;
      Integer at = this.cached(key);
      if (at != null) {
         return at;
      } else {
         int m = 3 * sigma;
         int b = r + 2 * m;
         int p = b + m;
         float[] img = new float[p * p];

         for (int y = 0; y < p; y++) {
            for (int x = 0; x < p; x++) {
               img[y * p + x] = shapeCoverage(x - m, y - m, r);
            }
         }

         float[] kernel = new float[2 * m + 1];
         float sum = 0.0F;

         for (int i = -m; i <= m; i++) {
            float v = (float)Math.exp(-(i * i) / (2.0 * sigma * sigma));
            kernel[i + m] = v;
            sum += v;
         }

         for (int i = 0; i < kernel.length; i++) {
            kernel[i] /= sum;
         }

         float[] tmp = new float[p * p];

         for (int y = 0; y < p; y++) {
            for (int x = 0; x < p; x++) {
               float acc = 0.0F;

               for (int k = -m; k <= m; k++) {
                  int xx = x + k;
                  float v = xx < 0 ? 0.0F : img[y * p + Math.min(p - 1, xx)];
                  acc += v * kernel[k + m];
               }

               tmp[y * p + x] = acc;
            }
         }

         byte[] a = new byte[b * b];

         for (int y = 0; y < b; y++) {
            for (int x = 0; x < b; x++) {
               float acc = 0.0F;

               for (int k = -m; k <= m; k++) {
                  int yy = y + k;
                  float v = yy < 0 ? 0.0F : tmp[Math.min(p - 1, yy) * p + x];
                  acc += v * kernel[k + m];
               }

               a[y * b + x] = (byte)Math.round(255.0F * Math.min(1.0F, acc));
            }
         }

         return this.put(key, b, b, a);
      }
   }

   private static float shapeCoverage(int x, int y, int r) {
      if (x + 1 <= 0 || y + 1 <= 0) {
         return 0.0F;
      } else {
         return x < r && y < r ? disk(x, y, r, r, r) : clamp01(x + 1.0F) * clamp01(y + 1.0F);
      }
   }

   private static float clamp01(float v) {
      return v < 0.0F ? 0.0F : (v > 1.0F ? 1.0F : v);
   }

   private static float disk(int x, int y, float cx, float cy, float rad) {
      int in = 0;
      float r2 = rad * rad;

      for (int sy = 0; sy < 8; sy++) {
         float py = y + (sy + 0.5F) / 8.0F - cy;

         for (int sx = 0; sx < 8; sx++) {
            float px = x + (sx + 0.5F) / 8.0F - cx;
            if (px > 0.0F || py > 0.0F || px * px + py * py <= r2) {
               in++;
            }
         }
      }

      return in / 64.0F;
   }

   private static float insideFrom(int x, int y, int t) {
      return clamp01(x + 1.0F - t) * clamp01(y + 1.0F - t);
   }

   private int put(long key, int w, int h, byte[] alpha) {
      int at = this.atlas.reserve(w, h);
      if (at >= 0) {
         this.atlas.putAlpha(at, w, h, alpha);
         this.cache.put(key, at);
      }

      return at;
   }
}
