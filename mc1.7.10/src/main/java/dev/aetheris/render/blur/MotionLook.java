package dev.aetheris.render.blur;

public record MotionLook(
   BlurStyle style,
   long lengthNs,
   float amount,
   double turning,
   double moving,
   float longest,
   float centre,
   float centreEdge,
   BlurQuality quality,
   boolean sharpHand
) {
   public MotionLook(
      BlurStyle style,
      long lengthNs,
      float amount,
      double turning,
      double moving,
      float longest,
      float centre,
      float centreEdge,
      BlurQuality quality,
      boolean sharpHand
   ) {
      if (style != BlurStyle.CAMERA) {
         turning = 1.0;
         moving = 1.0;
      }

      this.style = style;
      this.lengthNs = lengthNs;
      this.amount = amount;
      this.turning = turning;
      this.moving = moving;
      this.longest = longest;
      this.centre = centre;
      this.centreEdge = centreEdge;
      this.quality = quality;
      this.sharpHand = sharpHand;
   }

   public boolean acts() {
      return this.turning > 0.0 || this.moving > 0.0;
   }

   public long reachNs() {
      return this.style == BlurStyle.TRAIL ? 3L * this.lengthNs : this.lengthNs;
   }
}
