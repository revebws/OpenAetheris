package dev.aetheris.mc189.perf.mesh;

import java.util.Arrays;

public class WholeSplit {
   public static final int QUAD = 28;
   public static final int VERTEX = 7;
   private static final int LAST = 32;
   protected int[] part;
   protected int[] move = new int[0];
   protected int moved;
   private final int[] axis = new int[32];
   private final float[] plane = new float[32];
   private final float[] bounds = new float[128];
   private int kept;

   protected WholeSplit(int[] part) {
      this.part = part;
   }

   protected final void begin() {
      this.moved = 0;
      this.kept = 0;
   }

   protected final int split(WholeSprites s, int quads) {
      if (this.move.length < (this.moved + quads) * 28) {
         this.move = Arrays.copyOf(this.move, Math.max((this.moved + quads) * 28, 2 * this.move.length));
      }

      int staying = 0;

      for (int q = 0; q < quads; q++) {
         int at = q * 28;
         int across = this.plane(at);
         if (across >= 0 && this.whole(s, at) && !this.overLast(across, at)) {
            System.arraycopy(this.part, at, this.move, this.moved++ * 28, 28);
         } else {
            if (across >= 0) {
               this.remember(across, at);
            }

            if (staying != q) {
               System.arraycopy(this.part, at, this.part, staying * 28, 28);
            }

            staying++;
         }
      }

      return staying;
   }

   private int plane(int at) {
      for (int a = 0; a < 3; a++) {
         int p = this.part[at + a];
         if (this.part[at + 7 + a] == p && this.part[at + 14 + a] == p && this.part[at + 21 + a] == p) {
            return a;
         }
      }

      return -1;
   }

   private boolean whole(WholeSprites s, int at) {
      int alpha = this.part[at + 3] & this.part[at + 7 + 3] & this.part[at + 14 + 3] & this.part[at + 21 + 3];
      if (alpha >>> 24 != 255) {
         return false;
      } else {
         int n = this.sprite(s, at);
         return n != 0 && this.sprite(s, at + 7) == n && this.sprite(s, at + 14) == n && this.sprite(s, at + 21) == n;
      }
   }

   private int sprite(WholeSprites s, int vertex) {
      return s.at(Float.intBitsToFloat(this.part[vertex + 4]), Float.intBitsToFloat(this.part[vertex + 5]));
   }

   private float least(int at, int a) {
      return Math.min(Math.min(this.value(at, a), this.value(at + 7, a)), Math.min(this.value(at + 14, a), this.value(at + 21, a)));
   }

   private float most(int at, int a) {
      return Math.max(Math.max(this.value(at, a), this.value(at + 7, a)), Math.max(this.value(at + 14, a), this.value(at + 21, a)));
   }

   private float value(int vertex, int a) {
      return Float.intBitsToFloat(this.part[vertex + a]);
   }

   private boolean overLast(int across, int at) {
      float p = this.value(at, across);

      for (int i = Math.min(this.kept, 32) - 1; i >= 0; i--) {
         if (this.axis[i] == across && !(Math.abs(this.plane[i] - p) > 0.00625F)) {
            int a = across == 0 ? 1 : 0;
            int b = across == 2 ? 1 : 2;
            if (this.bounds[4 * i] < this.most(at, a)
               && this.bounds[4 * i + 1] > this.least(at, a)
               && this.bounds[4 * i + 2] < this.most(at, b)
               && this.bounds[4 * i + 3] > this.least(at, b)) {
               return true;
            }
         }
      }

      return false;
   }

   private void remember(int across, int at) {
      int i = this.kept++ % 32;
      int a = across == 0 ? 1 : 0;
      int b = across == 2 ? 1 : 2;
      this.axis[i] = across;
      this.plane[i] = this.value(at, across);
      this.bounds[4 * i] = this.least(at, a);
      this.bounds[4 * i + 1] = this.most(at, a);
      this.bounds[4 * i + 2] = this.least(at, b);
      this.bounds[4 * i + 3] = this.most(at, b);
   }
}
