package dev.aetheris.mc189.fixes;

public final class GlyphSize {
   private GlyphSize() {
   }

   public static int first(byte size) {
      return size >> 4 & 15;
   }

   public static int last(byte size) {
      return size & 15;
   }

   public static float drawn(byte size) {
      return size == 0 ? 0.0F : (last(size) + 1 - first(size)) / 2.0F + 1.0F;
   }

   public static int measured(byte size) {
      if (size == 0) {
         return 0;
      } else {
         return last(size) > 7 ? 9 : (last(size) + 1 - first(size)) / 2 + 1;
      }
   }

   public static int repaired(int column) {
      return column >>> 24 == 15 ? column & 15 : column;
   }
}
