package dev.aetheris.core;

public enum Category {
   HUD("HUD"),
   GAMEPLAY("Gameplay"),
   VISUAL("Visual"),
   PERFORMANCE("Performance");

   private final String label;

   private Category(String label) {
      this.label = label;
   }

   public String getLabel() {
      return this.label;
   }
}
