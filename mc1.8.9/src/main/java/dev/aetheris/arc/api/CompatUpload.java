package dev.aetheris.arc.api;

public final class CompatUpload {
   private static final boolean ON = !"false".equalsIgnoreCase(System.getProperty("aetheris.d3d11.batchVertices"));
   private static final boolean AB = Boolean.getBoolean("aetheris.d3d11.batchVerticesAB");
   private static int row;
   public static long saved;

   private CompatUpload() {
   }

   public static boolean enabled() {
      return ON && (!AB || row >= 5 && row < 15);
   }

   public static void nextRow() {
      row = (row + 1) % 20;
   }
}
