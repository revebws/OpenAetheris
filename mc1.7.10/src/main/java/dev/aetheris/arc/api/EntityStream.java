package dev.aetheris.arc.api;

public final class EntityStream {
   public static final boolean REQUESTED = Boolean.parseBoolean(System.getProperty("aetheris.d3d11.entityStream", "true"));
   public static final boolean COMPARE = REQUESTED && Boolean.getBoolean("aetheris.d3d11.entityStreamAB");
   private static int rows;

   private EntityStream() {
   }

   public static boolean direct() {
      return COMPARE && (rows / 5 + 1 & 2) == 0;
   }

   public static void nextRow() {
      if (COMPARE) {
         rows++;
      }
   }
}
