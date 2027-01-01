package dev.aetheris.render.blur;

public enum BlurQuality {
   AUTO("Auto"),
   LOW("Low"),
   MEDIUM("Medium"),
   HIGH("High");

   private final String label;

   private BlurQuality(String label) {
      this.label = label;
   }

   @Override
   public String toString() {
      return this.label;
   }
}
