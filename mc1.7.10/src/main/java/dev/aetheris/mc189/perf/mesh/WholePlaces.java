package dev.aetheris.mc189.perf.mesh;

import java.util.Arrays;
import java.util.List;
import net.minecraft.unmapped.C_74688326;

final class WholePlaces {
   static final int HOLED = 0;
   static final int WHOLE = 1;
   static final int WANTED = 2;

   private WholePlaces() {
   }

   static int arrange(List<C_74688326> sprites, int[] kinds, int width, int height) {
      int n = sprites.size();
      int changed = 0;
      boolean[] done = new boolean[n];

      for (int i = 0; i < n; i++) {
         if (kinds[i] == 2 && !done[i]) {
            int w = sprites.get(i).m_84112139();
            int h = sprites.get(i).m_32165798();
            int m = 0;
            int[] group = new int[n];
            int[] x = new int[n];
            int[] y = new int[n];
            int[] kind = new int[n];

            for (int k = 0; k < n; k++) {
               C_74688326 s = sprites.get(k);
               if (s.m_84112139() == w && s.m_32165798() == h) {
                  done[k] = true;
                  if (s.m_13377709() % w == 0 && s.m_57418196() % h == 0) {
                     group[m] = k;
                     x[m] = s.m_13377709() / w;
                     y[m] = s.m_57418196() / h;
                     kind[m++] = kinds[k];
                  }
               }
            }

            if (width % w == 0 && height % h == 0) {
               int[] to = order(width / w, height / h, Arrays.copyOf(x, m), Arrays.copyOf(y, m), Arrays.copyOf(kind, m));

               for (int kx = 0; kx < m; kx++) {
                  if (to[kx] != kx) {
                     sprites.get(group[kx]).m_94135459(width, height, x[to[kx]] * w, y[to[kx]] * h, false);
                     changed++;
                  }
               }
            }
         }
      }

      return changed;
   }

   static int[] order(int across, int down, int[] x, int[] y, int[] kind) {
      int n = x.length;
      int cells = across * down;
      int[] at = new int[cells];
      int[] far = new int[cells];
      int[] queue = new int[cells];
      Arrays.fill(at, -1);
      int i = 0;

      while (i < n) {
         at[y[i] * across + x[i]] = i++;
      }

      i = 0;
      Arrays.fill(far, Integer.MAX_VALUE);

      for (int c = 0; c < cells; c++) {
         if (at[c] < 0) {
            far[c] = 0;
            queue[i++] = c;
         }
      }

      spread(across, down, far, queue, i, null);
      int middle = -1;

      for (int cx = 0; cx < cells; cx++) {
         if (at[cx] >= 0 && (middle < 0 || far[cx] > far[middle])) {
            middle = cx;
         }
      }

      int[] places = new int[n];
      int found = 0;
      if (middle >= 0) {
         Arrays.fill(far, Integer.MAX_VALUE);
         far[middle] = 0;
         queue[0] = middle;
         i = spread(across, down, far, queue, 1, at);

         for (int k = 0; k < i; k++) {
            places[found++] = at[queue[k]];
         }

         for (int ix = 0; ix < n; ix++) {
            if (far[y[ix] * across + x[ix]] == Integer.MAX_VALUE) {
               places[found++] = ix;
            }
         }
      }

      int[] to = new int[n];
      int next = 0;

      for (int k = 2; k >= 0; k--) {
         for (int ixx = 0; ixx < n; ixx++) {
            if (kind[ixx] == k) {
               to[ixx] = places[next++];
            }
         }
      }

      return to;
   }

   private static int spread(int across, int down, int[] far, int[] queue, int end, int[] over) {
      for (int k = 0; k < end; k++) {
         int c = queue[k];
         int x = c % across;
         int y = c / across;

         for (int d = 0; d < 9; d++) {
            int to = Math.floorMod(y + d / 3 - 1, down) * across + Math.floorMod(x + d % 3 - 1, across);
            if (far[to] == Integer.MAX_VALUE && (over == null || over[to] >= 0)) {
               far[to] = far[c] + 1;
               queue[end++] = to;
            }
         }
      }

      return end;
   }
}
