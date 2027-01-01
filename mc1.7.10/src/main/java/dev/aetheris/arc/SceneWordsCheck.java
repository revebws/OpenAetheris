package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcEntity;
import java.util.Arrays;
import java.util.IdentityHashMap;

public final class SceneWordsCheck {
   private final IdentityHashMap<ArcEntity.DrawGroup, SceneWordsCheck.Seen> groups = new IdentityHashMap<>();
   private int last;

   public void begin() {
      this.groups.clear();
      this.last = 0;
   }

   public void entity(ArcEntity.DrawGroup[] used, int n, int at) {
      this.settle(used, n);
      this.last = at;
   }

   private void settle(ArcEntity.DrawGroup[] used, int n) {
      for (int i = 0; i < n; i++) {
         ArcEntity.DrawGroup g = used[i];
         SceneWordsCheck.Seen s = this.groups.computeIfAbsent(g, k -> new SceneWordsCheck.Seen());
         if (g.count > s.at.length) {
            s.at = Arrays.copyOf(s.at, Math.max(s.at.length * 2, g.count));
         }

         while (s.n < g.count) {
            s.at[s.n++] = this.last;
         }
      }
   }

   public String compare(ArcEntity.DrawGroup[] used, int n) {
      this.settle(used, n);

      for (int i = 0; i < n; i++) {
         ArcEntity.DrawGroup g = used[i];
         SceneWordsCheck.Seen s = this.groups.get(g);
         g.close();
         if (s.n != g.count || g.placed != g.count) {
            return "group " + i + " of " + n + ": " + g.count + " records, " + s.n + " counted, " + g.placed + " noted";
         }

         int k = Arrays.mismatch(s.at, 0, s.n, g.places, 0, s.n);
         if (k >= 0) {
            return "group " + i + " of " + n + ", record " + k + " of " + s.n + ": noted at " + g.places[k] + ", counted at " + s.at[k];
         }
      }

      return null;
   }

   private static final class Seen {
      int[] at = new int[8];
      int n;
   }
}
