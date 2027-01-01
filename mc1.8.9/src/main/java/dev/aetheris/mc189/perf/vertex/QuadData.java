package dev.aetheris.mc189.perf.vertex;

public final class QuadData {
   private QuadData() {
   }

   private static int component(float value) {
      return (int)(value * 255.0F) & 0xFF;
   }

   public static int color(float red, float green, float blue, float alpha) {
      return component(red) | component(green) << 8 | component(blue) << 16 | component(alpha) << 24;
   }

   public static void position(int[] data, int offset, float x, float y, float z) {
      data[offset] = Float.floatToRawIntBits(x + 0.0F);
      data[offset + 1] = Float.floatToRawIntBits(y + 0.0F);
      data[offset + 2] = Float.floatToRawIntBits(z + 0.0F);
   }

   public static void particle(int[] data, int offset, float x, float y, float z, float u, float v, int color, int light) {
      position(data, offset, x, y, z);
      data[offset + 3] = Float.floatToRawIntBits(u);
      data[offset + 4] = Float.floatToRawIntBits(v);
      data[offset + 5] = color;
      data[offset + 6] = light;
   }
}
