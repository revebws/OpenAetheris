package dev.aetheris.shaders;

public final class KeptValues {
   static final double FARTHEST = 3.2E7;
   public double wetness;
   public double eyeBlockLight;
   public double eyeSkyLight;
   public double centerDepth = 1.0;
   public final double[] camera = new double[3];
   public final double[] modelView = identity();
   public final double[] projection = identity();

   public void set(KeptValues o) {
      this.wetness = o.wetness;
      this.eyeBlockLight = o.eyeBlockLight;
      this.eyeSkyLight = o.eyeSkyLight;
      this.centerDepth = o.centerDepth;
      System.arraycopy(o.camera, 0, this.camera, 0, 3);
      System.arraycopy(o.modelView, 0, this.modelView, 0, 16);
      System.arraycopy(o.projection, 0, this.projection, 0, 16);
   }

   public double wetness(double rain, boolean first, double seconds, PackConfig pack) {
      double to = StandardUniforms.unit(rain);
      this.wetness = first ? to : HalfLife.wetness(this.wetness, to, seconds, pack);
      return this.wetness;
   }

   public void eyeLight(int block, int sky, boolean first, double seconds, PackConfig pack) {
      this.eyeBlockLight = first ? block : HalfLife.toward(this.eyeBlockLight, block, seconds, pack.eyeBrightnessHalflife);
      this.eyeSkyLight = first ? sky : HalfLife.toward(this.eyeSkyLight, sky, seconds, pack.eyeBrightnessHalflife);
   }

   public double centerDepth(double depth, boolean first, double seconds, PackConfig pack) {
      if (!Double.isNaN(depth)) {
         double to = StandardUniforms.unit(depth);
         this.centerDepth = first ? to : HalfLife.toward(this.centerDepth, to, seconds, pack.centerDepthHalflife);
      }

      return this.centerDepth;
   }

   public double coordinate(int axis, double v) {
      return Double.isNaN(v) ? this.camera[axis] : Math.max(-3.2E7, Math.min(3.2E7, v));
   }

   public static double[] matrix(double[] m, double[] before) {
      for (double v : m) {
         if (!Double.isFinite(v)) {
            return (double[])before.clone();
         }
      }

      return m;
   }

   private static double[] identity() {
      double[] m = new double[16];
      m[0] = m[5] = m[10] = m[15] = 1.0;
      return m;
   }
}
