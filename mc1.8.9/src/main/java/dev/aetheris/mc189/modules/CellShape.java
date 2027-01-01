package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.CellsSetting;
import java.util.Arrays;

final class CellShape {
   private CellShape() {
   }

   static float[] cover(CellsSetting cells, float cell, float margin) {
      float[] xs = edges(cells.columns(), cell, margin);
      float[] ys = edges(cells.rows(), cell, margin);
      float[] out = new float[64];
      int n = 0;

      for (int j = 0; j + 1 < ys.length; j++) {
         if (!(ys[j + 1] - ys[j] < 1.0E-4F)) {
            float y = (ys[j] + ys[j + 1]) / 2.0F;
            float start = Float.NaN;

            for (int i = 0; i < xs.length; i++) {
               boolean on = i + 1 < xs.length && covered(cells, (xs[i] + xs[i + 1]) / 2.0F, y, cell, margin);
               if (on && Float.isNaN(start)) {
                  start = xs[i];
               } else if (!on && !Float.isNaN(start)) {
                  if (n + 4 > out.length) {
                     out = Arrays.copyOf(out, out.length * 2);
                  }

                  out[n++] = start;
                  out[n++] = ys[j];
                  out[n++] = xs[i];
                  out[n++] = ys[j + 1];
                  start = Float.NaN;
               }
            }
         }
      }

      return Arrays.copyOf(out, n);
   }

   private static float[] edges(int count, float cell, float margin) {
      float[] e = new float[count * 2];

      for (int i = 0; i < count; i++) {
         e[i * 2] = i * cell - margin;
         e[i * 2 + 1] = (i + 1) * cell + margin;
      }

      Arrays.sort(e);
      return e;
   }

   private static boolean covered(CellsSetting cells, float x, float y, float cell, float margin) {
      int fromX = (int)Math.floor((x - margin) / cell);
      int toX = (int)Math.floor((x + margin) / cell);
      int fromY = (int)Math.floor((y - margin) / cell);
      int toY = (int)Math.floor((y + margin) / cell);

      for (int cy = fromY; cy <= toY; cy++) {
         for (int cx = fromX; cx <= toX; cx++) {
            if (cells.get(cx, cy)) {
               return true;
            }
         }
      }

      return false;
   }
}
