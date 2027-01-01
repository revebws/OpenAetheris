package dev.aetheris.module;

public final class PortalSide {
   public static final String ID = "otherWorld";
   public static final String NAME = "Position in the other dimension";
   public static final String DESCRIPTION = "Where a portal leads: one block in the Nether is eight in the Overworld.";

   private PortalSide() {
   }

   public static String name(boolean overworld, boolean nether) {
      return overworld ? "Nether" : (nether ? "Overworld" : null);
   }

   public static long block(double position, boolean nether) {
      return (long)Math.floor(nether ? position * 8.0 : position / 8.0);
   }
}
