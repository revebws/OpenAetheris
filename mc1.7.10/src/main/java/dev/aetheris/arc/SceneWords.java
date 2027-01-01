package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcEntity;
import java.util.Arrays;

public final class SceneWords {
   public int[] data = new int[256];

   public int write(ArcEntity.DrawGroup[] order, int n) {
      int at = 0;

      for (int i = 0; i < n; i++) {
         ArcEntity.DrawGroup g = order[i];
         int count = g.count;
         g.close();
         if (g.placed != count || g.base != null) {
            return -1;
         }

         if (at + count > this.data.length) {
            this.data = Arrays.copyOf(this.data, Math.max(this.data.length * 2, at + count));
         }

         if (count < 8) {
            this.few(g.places, at, count);
         } else {
            System.arraycopy(g.places, 0, this.data, at, count);
         }

         at += count;
      }

      return at;
   }

   private void few(int[] places, int at, int count) {
      int[] to = this.data;

      for (int i = 0; i < count; i++) {
         to[at + i] = places[i];
      }
   }
}
