package dev.aetheris.mc189.arc;

final class ArcWorld {
   private ArcWorld() {
   }

   static boolean terrain() {
      return ArcTerrainBridge.active();
   }

   static long frames() {
      return 0L;
   }

   static long skippedNoMatrices() {
      return 0L;
   }
}
