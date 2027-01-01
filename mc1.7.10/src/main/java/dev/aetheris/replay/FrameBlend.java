package dev.aetheris.replay;

import java.util.stream.IntStream;

public final class FrameBlend {
   private static final int STEPS = 65535;
   private static final float[] EDITOR = new float[256];
   private static final float[] LIGHT = new float[256];
   private static final byte[] FROM_EDITOR = new byte[65536];
   private static final byte[] FROM_LIGHT = new byte[65536];
   public final int width;
   public final int height;
   private final float[] weights;
   private final boolean linear;
   private final float[] sums;
   private int added;

   public FrameBlend(int width, int height, float[] weights, boolean linear) {
      this.width = width;
      this.height = height;
      this.linear = linear;
      this.weights = (float[])weights.clone();
      float sum = 0.0F;

      for (float w : weights) {
         sum += w;
      }

      for (int i = 0; i < weights.length; i++) {
         this.weights[i] = this.weights[i] / (sum <= 0.0F ? 1.0F : sum);
      }

      this.sums = new float[width * height * 3];
   }

   public void add(byte[] rgba, boolean bottomUp) {
      float[] products = new float[256];

      for (int v = 0; v < 256; v++) {
         products[v] = (this.linear ? LIGHT : EDITOR)[v] * this.weights[this.added];
      }

      this.added++;
      IntStream.range(0, this.height).parallel().forEach(row -> {
         int from = (bottomUp ? this.height - 1 - row : row) * this.width * 4;
         int to = row * this.width * 3;

         for (int x = 0; x < this.width; to += 3) {
            this.sums[to] = this.sums[to] + products[rgba[from] & 255];
            this.sums[to + 1] = this.sums[to + 1] + products[rgba[from + 1] & 255];
            this.sums[to + 2] = this.sums[to + 2] + products[rgba[from + 2] & 255];
            x++;
            from += 4;
         }
      });
   }

   public static byte[] upright(byte[] rgba, int width, int height, boolean bottomUp) {
      int row = width * 4;
      byte[] out = new byte[row * height];

      for (int y = 0; y < height; y++) {
         System.arraycopy(rgba, (bottomUp ? height - 1 - y : y) * row, out, y * row, row);
      }

      for (int i = 3; i < out.length; i += 4) {
         out[i] = -1;
      }

      return out;
   }

   public boolean complete() {
      return this.added >= this.weights.length;
   }

   public byte[] result() {
      byte[] encode = this.linear ? FROM_LIGHT : FROM_EDITOR;
      byte[] out = new byte[this.width * this.height * 4];
      IntStream.range(0, this.height).parallel().forEach(row -> {
         int from = row * this.width * 3;
         int to = row * this.width * 4;

         for (int x = 0; x < this.width; to += 4) {
            for (int c = 0; c < 3; c++) {
               out[to + c] = encode[Math.min(65535, Math.round(this.sums[from + c] * 65535.0F))];
            }

            out[to + 3] = -1;
            x++;
            from += 3;
         }
      });
      return out;
   }

   static {
      for (int i = 0; i < 256; i++) {
         double v = i / 255.0;
         EDITOR[i] = (float)v;
         LIGHT[i] = (float)(v <= 0.04045 ? v / 12.92 : StrictMath.pow((v + 0.055) / 1.055, 2.4));
      }

      for (int i = 0; i <= 65535; i++) {
         double v = i / 65535.0;
         FROM_EDITOR[i] = (byte)Math.round(v * 255.0);
         FROM_LIGHT[i] = (byte)Math.round((v <= 0.0031308 ? v * 12.92 : 1.055 * StrictMath.pow(v, 0.4166666666666667) - 0.055) * 255.0);
      }
   }
}
