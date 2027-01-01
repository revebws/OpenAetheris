package dev.aetheris.render;

import java.util.Arrays;

public final class SkinPlates {
   public static final int SIZE = 64;
   static final int VISIBLE = 26;
   public static final int FACE = 20;

   private SkinPlates() {
   }

   public static int most(boolean slim) {
      int sum = 0;

      for (SkinPlates.Part p : SkinPlates.Part.values()) {
         sum += p.most(slim);
      }

      return sum;
   }

   public static long[] visible(int[] argb, int width, int height) {
      if (width == 64 && height == 64 && argb.length >= 4096) {
         long[] rows = new long[64];

         for (int v = 0; v < 64; v++) {
            for (int u = 0; u < 64; u++) {
               if (argb[v * 64 + u] >>> 24 >= 26) {
                  rows[v] |= 1L << u;
               }
            }
         }

         return rows;
      } else {
         return null;
      }
   }

   public static float[] faces(long[] visible, SkinPlates.Part part, boolean slim) {
      return new SkinPlates.Box(visible, part, slim).build();
   }

   private static final class Box {
      private static final int[] X = new int[]{1, 0, 0};
      private static final int[] Y = new int[]{0, 1, 0};
      private static final int[] Z = new int[]{0, 0, 1};
      private static final int[] LEFT = new int[]{-1, 0, 0};
      private static final int[] UP = new int[]{0, -1, 0};
      private static final int[] FRONT = new int[]{0, 0, -1};
      private final long[] visible;
      private final float height;
      private final SkinPlates.Side[] sides;
      private float[] faces = new float[1280];
      private int size;

      Box(long[] visible, SkinPlates.Part p, boolean slim) {
         this.visible = visible;
         this.height = p.out;
         int w = p.width(slim);
         int h = p.height;
         int d = p.depth;
         int x = p.x(slim);
         int y = p.y;
         int z = p.z;
         int u = p.u;
         int middle = p.v + d;
         this.sides = new SkinPlates.Side[]{
            new SkinPlates.Side(new int[]{x, y, z + d}, X, FRONT, UP, w, d, u + d, p.v, false),
            new SkinPlates.Side(new int[]{x, y + h, z}, X, Z, Y, w, d, u + d + w, p.v, true),
            new SkinPlates.Side(new int[]{x, y, z + d}, FRONT, Y, LEFT, d, h, u, middle, false),
            new SkinPlates.Side(new int[]{x, y, z}, X, Y, FRONT, w, h, u + d, middle, false),
            new SkinPlates.Side(new int[]{x + w, y, z}, Z, Y, X, d, h, u + d + w, middle, false),
            new SkinPlates.Side(new int[]{x + w, y, z + d}, LEFT, Y, Z, w, h, u + d + w + d, middle, false)
         };
      }

      float[] build() {
         for (SkinPlates.Side s : this.sides) {
            this.fronts(s);

            for (int step = -1; step <= 1; step += 2) {
               this.sidesAlong(s, step, false);
               this.sidesAlong(s, step, true);
            }
         }

         return Arrays.copyOf(this.faces, this.size);
      }

      private boolean seen(SkinPlates.Side s, int column, int row) {
         int v = s.flipped ? s.v + s.rows - 1 - row : s.v + row;
         return (this.visible[v] >>> s.u + column & 1L) != 0L;
      }

      private void fronts(SkinPlates.Side s) {
         boolean[] taken = new boolean[s.columns * s.rows];

         for (int row = 0; row < s.rows; row++) {
            for (int column = 0; column < s.columns; column++) {
               int right = column;

               while (right < s.columns && !taken[row * s.columns + right] && this.seen(s, right, row)) {
                  right++;
               }

               if (right != column) {
                  int bottom = row + 1;

                  while (bottom < s.rows && this.whole(s, taken, column, right, bottom)) {
                     bottom++;
                  }

                  for (int r = row; r < bottom; r++) {
                     Arrays.fill(taken, r * s.columns + column, r * s.columns + right, true);
                  }

                  this.plane(s, column, row, right, bottom, this.height, 1);
                  column = right - 1;
               }
            }
         }
      }

      private boolean whole(SkinPlates.Side s, boolean[] taken, int from, int to, int row) {
         for (int c = from; c < to; c++) {
            if (taken[row * s.columns + c] || !this.seen(s, c, row)) {
               return false;
            }
         }

         return true;
      }

      private void sidesAlong(SkinPlates.Side s, int step, boolean across) {
         int lines = across ? s.columns : s.rows;
         int length = across ? s.rows : s.columns;

         for (int line = 0; line < lines; line++) {
            int from = 0;

            while (from < length) {
               int to = from;

               while (to < length && (across ? this.ends(s, line, to, step, 0) : this.ends(s, to, line, 0, step))) {
                  to++;
               }

               if (to == from) {
                  from++;
               } else {
                  boolean border = line == (step < 0 ? 0 : lines - 1);
                  int edge = step < 0 ? line : line + 1;
                  if (across) {
                     this.face(
                        this.point(s, edge, from, this.height),
                        this.point(s, edge, to, this.height),
                        this.point(s, edge, from, 0.0F),
                        s.right,
                        step,
                        s.u + line + 0.5F,
                        s.vAt(from),
                        s.u + line + 0.5F,
                        s.vAt(to),
                        s.u + line + 0.5F,
                        s.vAt(from)
                     );
                     if (border) {
                        this.plane(s, line, from, line + 1, to, 0.0F, -1);
                     }
                  } else {
                     float v = s.vAt(line + 0.5F);
                     this.face(
                        this.point(s, from, edge, this.height),
                        this.point(s, to, edge, this.height),
                        this.point(s, from, edge, 0.0F),
                        s.down,
                        step,
                        s.u + from,
                        v,
                        s.u + to,
                        v,
                        s.u + from,
                        v
                     );
                     if (border) {
                        this.plane(s, from, line, to, line + 1, 0.0F, -1);
                     }
                  }

                  from = to;
               }
            }
         }
      }

      private boolean ends(SkinPlates.Side s, int column, int row, int right, int down) {
         if (!this.seen(s, column, row)) {
            return false;
         } else {
            int c = column + right;
            int r = row + down;
            if (c >= 0 && c < s.columns && r >= 0 && r < s.rows) {
               return !this.seen(s, c, r);
            } else {
               for (SkinPlates.Side next : this.sides) {
                  if (right * dot(next.out, s.right) + down * dot(next.out, s.down) == 1) {
                     int nextColumn = 0;
                     int nextRow = 0;

                     for (int i = 0; i < 3; i++) {
                        int middle = 2 * (s.at[i] - next.at[i]) + (2 * column + 1) * s.right[i] + (2 * row + 1) * s.down[i];
                        nextColumn += middle * next.right[i];
                        nextRow += middle * next.down[i];
                     }

                     return !this.seen(next, Math.clamp((long)(nextColumn >> 1), 0, next.columns - 1), Math.clamp((long)(nextRow >> 1), 0, next.rows - 1));
                  }
               }

               throw new IllegalStateException("a box has six sides");
            }
         }
      }

      private static int dot(int[] a, int[] b) {
         return a[0] * b[0] + a[1] * b[1] + a[2] * b[2];
      }

      private float[] point(SkinPlates.Side s, int column, int row, float above) {
         float right = column * (s.columns + 2.0F * this.height) / s.columns - this.height;
         float down = row * (s.rows + 2.0F * this.height) / s.rows - this.height;
         float[] p = new float[3];

         for (int i = 0; i < 3; i++) {
            p[i] = s.at[i] + right * s.right[i] + down * s.down[i] + above * s.out[i];
         }

         return p;
      }

      private void plane(SkinPlates.Side s, int left, int top, int right, int bottom, float above, int way) {
         this.face(
            this.point(s, left, top, above),
            this.point(s, right, top, above),
            this.point(s, left, bottom, above),
            s.out,
            way,
            s.u + left,
            s.vAt(top),
            s.u + right,
            s.vAt(top),
            s.u + left,
            s.vAt(bottom)
         );
      }

      private void face(float[] p, float[] a, float[] b, int[] out, int way, float pu, float pv, float au, float av, float bu, float bv) {
         float turn = 0.0F;

         for (int i = 0; i < 3; i++) {
            int j = (i + 1) % 3;
            int k = (i + 2) % 3;
            turn += ((b[j] - p[j]) * (a[k] - p[k]) - (b[k] - p[k]) * (a[j] - p[j])) * out[i] * way;
         }

         if (this.size + 20 > this.faces.length) {
            this.faces = Arrays.copyOf(this.faces, this.faces.length * 2);
         }

         float[] far = new float[]{a[0] + b[0] - p[0], a[1] + b[1] - p[1], a[2] + b[2] - p[2]};
         if (turn > 0.0F) {
            this.corner(a, au, av);
            this.corner(p, pu, pv);
            this.corner(b, bu, bv);
         } else {
            this.corner(b, bu, bv);
            this.corner(p, pu, pv);
            this.corner(a, au, av);
         }

         this.corner(far, au + bu - pu, av + bv - pv);
      }

      private void corner(float[] p, float u, float v) {
         this.faces[this.size++] = p[0];
         this.faces[this.size++] = p[1];
         this.faces[this.size++] = p[2];
         this.faces[this.size++] = u / 64.0F;
         this.faces[this.size++] = v / 64.0F;
      }
   }

   public static enum Part {
      HAT(32, 0, -4, -8, -4, 8, 8, 8, 0.5F),
      JACKET(16, 32, -4, 0, -2, 8, 12, 4, 0.25F),
      LEFT_SLEEVE(48, 48, -1, -2, -2, 4, 12, 4, 0.25F),
      RIGHT_SLEEVE(40, 32, -3, -2, -2, 4, 12, 4, 0.25F),
      LEFT_TROUSER(0, 48, -2, 0, -2, 4, 12, 4, 0.25F),
      RIGHT_TROUSER(0, 32, -2, 0, -2, 4, 12, 4, 0.25F);

      final int u;
      final int v;
      final int x;
      final int y;
      final int z;
      final int width;
      final int height;
      final int depth;
      final float out;

      private Part(int u, int v, int x, int y, int z, int width, int height, int depth, float out) {
         this.u = u;
         this.v = v;
         this.x = x;
         this.y = y;
         this.z = z;
         this.width = width;
         this.height = height;
         this.depth = depth;
         this.out = out;
      }

      private boolean sleeve() {
         return this == LEFT_SLEEVE || this == RIGHT_SLEEVE;
      }

      private int width(boolean slim) {
         return slim && this.sleeve() ? 3 : this.width;
      }

      private int x(boolean slim) {
         return slim && this == RIGHT_SLEEVE ? -2 : this.x;
      }

      public int most(boolean slim) {
         int w = this.width(slim);
         int pixels = 2 * (w * this.height + w * this.depth + this.height * this.depth);
         return pixels / 2 + 2 * pixels + 4 * (w + this.height + this.depth);
      }
   }

   private static final class Side {
      final int[] at;
      final int[] right;
      final int[] down;
      final int[] out;
      final int columns;
      final int rows;
      final int u;
      final int v;
      final boolean flipped;

      Side(int[] at, int[] right, int[] down, int[] out, int columns, int rows, int u, int v, boolean flipped) {
         this.at = at;
         this.right = right;
         this.down = down;
         this.out = out;
         this.columns = columns;
         this.rows = rows;
         this.u = u;
         this.v = v;
         this.flipped = flipped;
      }

      float vAt(float row) {
         return this.flipped ? this.v + this.rows - row : this.v + row;
      }
   }
}
