package dev.aetheris.users;

import java.util.Arrays;

public final class LogoPicture {
   public static final int SIZE = 512;
   private static final int PEAK = 10793727;
   private static final int WING = 6847487;
   private static final float[][] PARTS = new float[][]{
      {0.01F, 0.875F, 0.46F, 0.055F, 0.59F, 0.055F, 0.66F, 0.195F, 0.29F, 0.875F}, {0.71F, 0.295F, 0.99F, 0.875F, 0.71F, 0.875F, 0.57F, 0.555F}
   };
   private static final int LINES = 16;

   private LogoPicture() {
   }

   public static int[][] levels() {
      float[][] covered = new float[][]{new float[262144], new float[262144]};

      for (int part = 0; part < 2; part++) {
         fill(PARTS[part], covered[part]);
      }

      int[][] levels = new int[Integer.numberOfTrailingZeros(512) + 1][];
      int i = 0;

      for (int size = 512; i < levels.length; size /= 2) {
         levels[i] = colours(covered, size);
         if (size > 1) {
            covered = new float[][]{half(covered[0], size), half(covered[1], size)};
         }

         i++;
      }

      return levels;
   }

   private static void fill(float[] outline, float[] covered) {
      for (int line = 0; line < 8192; line++) {
         float y = (line + 0.5F) / 16.0F;
         float left = left(outline, y);
         float right = right(outline, y);
         if (!(left >= right)) {
            int row = line / 16 * 512;
            int first = (int)left;
            int last = Math.min(511, (int)right);

            for (int x = first; x <= last; x++) {
               covered[row + x] = covered[row + x] + (Math.min(right, (float)(x + 1)) - Math.max(left, (float)x)) / 16.0F;
            }
         }
      }
   }

   private static float left(float[] outline, float y) {
      float at = Float.MAX_VALUE;

      for (int i = 0; i < outline.length; i += 2) {
         at = Math.min(at, crossing(outline, i, y, Float.MAX_VALUE));
      }

      return at;
   }

   private static float right(float[] outline, float y) {
      float at = -1.0F;

      for (int i = 0; i < outline.length; i += 2) {
         at = Math.max(at, crossing(outline, i, y, -1.0F));
      }

      return at;
   }

   private static float crossing(float[] outline, int i, float y, float none) {
      int j = (i + 2) % outline.length;
      float ya = outline[i + 1] * 512.0F;
      float yb = outline[j + 1] * 512.0F;
      if (!(y < Math.min(ya, yb)) && !(y >= Math.max(ya, yb))) {
         float xa = outline[i] * 512.0F;
         float xb = outline[j] * 512.0F;
         return xa + (xb - xa) * (y - ya) / (yb - ya);
      } else {
         return none;
      }
   }

   private static float[] half(float[] of, int size) {
      int to = size / 2;
      float[] half = new float[to * to];

      for (int i = 0; i < half.length; i++) {
         int at = i / to * 2 * size + i % to * 2;
         half[i] = (of[at] + of[at + 1] + of[at + size] + of[at + size + 1]) / 4.0F;
      }

      return half;
   }

   private static int[] colours(float[][] covered, int size) {
      int[] argb = new int[size * size];

      for (int y = 0; y < size; y++) {
         float row = Math.min(Math.max((y + 0.5F) / size, 0.3F), 0.87F) * 512.0F;
         float middle = (right(PARTS[0], row) + left(PARTS[1], row)) / 2.0F * size / 512.0F;

         for (int x = 0; x < size; x++) {
            float peak = covered[0][y * size + x];
            float wing = covered[1][y * size + x];
            float all = peak + wing;
            float share = all > 0.0F ? wing / all : (x + 0.5F > middle ? 1.0F : 0.0F);
            argb[y * size + x] = Math.round(Math.min(1.0F, all) * 255.0F) << 24 | mix(share, 16) << 16 | mix(share, 8) << 8 | mix(share, 0);
         }
      }

      return argb;
   }

   private static int mix(float share, int shift) {
      int a = 10793727 >> shift & 0xFF;
      int b = 6847487 >> shift & 0xFF;
      return Math.round(a + (b - a) * share);
   }

   static double covered(int[] argb) {
      return Arrays.stream(argb).mapToDouble(c -> c >>> 24).sum() / 255.0 / argb.length;
   }
}
