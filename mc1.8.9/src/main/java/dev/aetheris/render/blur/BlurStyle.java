package dev.aetheris.render.blur;

public enum BlurStyle {
   CAMERA("Camera"),
   FRAME_BLEND("Frame blend"),
   TRAIL("Trail");

   private final String label;

   private BlurStyle(String label) {
      this.label = label;
   }

   @Override
   public String toString() {
      return this.label;
   }
}
