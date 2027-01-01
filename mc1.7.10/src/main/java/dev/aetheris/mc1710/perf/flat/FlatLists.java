package dev.aetheris.mc1710.perf.flat;

public final class FlatLists {
   public static final float SCALE = 1.000001F;
   public static boolean active;
   public static float offsetX;
   public static float offsetY;
   public static float offsetZ;
   public static boolean abOff;

   private FlatLists() {
   }

   public static void bake(int[] buffer, int ints) {
      double s = 1.000001F;
      double ox = offsetX;
      double oy = offsetY;
      double oz = offsetZ;

      for (int i = 0; i + 2 < ints; i += 8) {
         buffer[i] = Float.floatToRawIntBits((float)(ox + s * (Float.intBitsToFloat(buffer[i]) + 8.0) - 8.0));
         buffer[i + 1] = Float.floatToRawIntBits((float)(oy + s * (Float.intBitsToFloat(buffer[i + 1]) + 8.0) - 8.0));
         buffer[i + 2] = Float.floatToRawIntBits((float)(oz + s * (Float.intBitsToFloat(buffer[i + 2]) + 8.0) - 8.0));
      }
   }
}
