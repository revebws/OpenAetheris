package dev.aetheris.arc.api;

public final class ArcSwitches {
   public static volatile boolean packDirect = !"false".equalsIgnoreCase(System.getProperty("aetheris.arc.packDirect"));
   public static volatile boolean statSnap = !"false".equalsIgnoreCase(System.getProperty("aetheris.arc.statSnap"));

   private ArcSwitches() {
   }
}
