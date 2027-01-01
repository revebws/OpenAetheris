package dev.aetheris.mc189.shaders;

public final class ShadowView {
   private static final double NEAR = 0.05;
   private static final double FAR = 256.0;

   private ShadowView() {
   }

   public static boolean sees(float[] projection, float[] modelview, double dx, double dy, double dz, double radius) {
      double sx = modelview[0] * dx + modelview[4] * dy + modelview[8] * dz + modelview[12];
      double sy = modelview[1] * dx + modelview[5] * dy + modelview[9] * dz + modelview[13];
      double depth = -(modelview[2] * dx + modelview[6] * dy + modelview[10] * dz + modelview[14]);
      if (!(depth < 0.05 - radius) && !(depth > 256.0 + radius)) {
         double ax = 1.0 / projection[0];
         double ay = 1.0 / projection[5];
         return projection[11] != 0.0F
            ? Math.abs(sx) <= depth * ax + radius * Math.sqrt(1.0 + ax * ax) && Math.abs(sy) <= depth * ay + radius * Math.sqrt(1.0 + ay * ay)
            : Math.abs(sx) <= ax + radius && Math.abs(sy) <= ay + radius;
      } else {
         return false;
      }
   }

   public static int renderSections(float shadowDistance, float mul) {
      return mul > 0.0F ? (int)Math.ceil(shadowDistance * mul / 16.0) + 1 : -1;
   }

   public static boolean inSections(int sections, double cx, double cy, double cz, double bx, double by, double bz) {
      return sections < 0
         || Math.abs(section(bx) - section(cx)) <= sections
            && Math.abs(section(by) - section(cy)) <= sections
            && Math.abs(section(bz) - section(cz)) <= sections;
   }

   private static int section(double v) {
      return (int)Math.floor(v / 16.0);
   }
}
