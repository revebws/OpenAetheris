package dev.aetheris.mc189.compat;

import dev.aetheris.mc189.perf.PerfConfig;
import java.nio.FloatBuffer;

public final class LateCloudDepth {
   static final boolean ENABLED = PerfConfig.bool("aetheris.lateclouddepth", true);
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.cloudDepthAB");
   private static final boolean SHOT = "clouddepth".equals(System.getProperty("aetheris.abshot.opt"));
   public static boolean abOff = AB;
   private static int abRow;
   public static final String FORCE = System.getProperty("aetheris.diag.cloudDepthCheck", "");
   private static final double EPS = 1.0E-5;
   private static final double MIN_ABOVE = 1.0;
   private static boolean planeSet;
   private static float plane;
   private static final float[] cloudProjection = new float[16];
   private static final float[] terrainProjection = new float[16];
   private static final float[] modelview = new float[16];
   static long lateFrames;
   static long earlyFrames;
   private static long rowLate;
   private static long rowEarly;

   private LateCloudDepth() {
   }

   public static void plane(float bottom) {
      plane = bottom;
      planeSet = true;
   }

   static float bottom() {
      return plane;
   }

   static boolean wanted() {
      return planeSet && !abOff && (ENABLED || AB || SHOT);
   }

   static void noteProjection(float[] m, int offset) {
      System.arraycopy(m, offset, cloudProjection, 0, 16);
   }

   static void forget() {
      planeSet = false;
   }

   public static boolean safe(int[] origins, int count, int[] box, double ex, double ey, double ez, FloatBuffer projection, FloatBuffer view) {
      if (!planeSet) {
         return false;
      } else {
         for (int i = 0; i < 16; i++) {
            terrainProjection[i] = projection.get(i);
            modelview[i] = view.get(i);
         }

         float[] p = terrainProjection;
         float[] c = cloudProjection;
         if (p[3] == 0.0F
            && p[7] == 0.0F
            && p[11] == -1.0F
            && p[15] == 0.0F
            && c[3] == 0.0F
            && c[7] == 0.0F
            && c[11] == -1.0F
            && c[15] == 0.0F
            && p[2] == c[2]
            && p[6] == c[6]) {
            for (int i : new int[]{0, 1, 4, 5, 8, 9, 12, 13}) {
               if (Math.abs(p[i] - c[i]) > 1.0E-6F * Math.max(1.0F, Math.abs(p[i]))) {
                  return false;
               }
            }

            float[] m = modelview;
            if (m[3] == 0.0F && m[7] == 0.0F && m[11] == 0.0F && m[15] == 1.0F) {
               double a00 = m[0];
               double a01 = m[4];
               double a02 = m[8];
               double a10 = m[1];
               double a11 = m[5];
               double a12 = m[9];
               double a20 = m[2];
               double a21 = m[6];
               double a22 = m[10];
               double c00 = a11 * a22 - a12 * a21;
               double c01 = a12 * a20 - a10 * a22;
               double c02 = a10 * a21 - a11 * a20;
               double det = a00 * c00 + a01 * c01 + a02 * c02;
               if (!(Math.abs(det) > 1.0E-12)) {
                  return false;
               } else {
                  double i10 = (a12 * a20 - a10 * a22) / det;
                  double i11 = (a00 * a22 - a02 * a20) / det;
                  double i12 = (a02 * a10 - a00 * a12) / det;
                  double eyeY = -(i10 * m[12] + i11 * m[13] + i12 * m[14]);
                  double above = plane - eyeY;
                  if (!(above >= 1.0)) {
                     return false;
                  } else {
                     double pt10 = p[10];
                     double pt14 = p[14];
                     double pc10 = c[10];
                     double pc14 = c[14];
                     if (pt14 < 0.0 && pc14 < 0.0) {
                        double r0 = m[2];
                        double r1 = m[6];
                        double r2 = m[10];
                        double r3 = m[14];
                        if (count == 0) {
                           return true;
                        } else {
                           if (box != null) {
                              double r = (box[4] - ey + 17.0 - eyeY) / above;
                              if (r <= 0.0) {
                                 return true;
                              }

                              double zMax = -r3
                                 + farther(r0, box[0] - ex, box[3] - ex + 16.0)
                                 + farther(r1, box[1] - ey, box[4] - ey + 17.0)
                                 + farther(r2, box[2] - ez, box[5] - ez + 16.0);
                              if (r < 1.0 && pc14 * r - pt14 >= 0.0 && (zMax <= 0.0 || passes(pt10, pt14, pc10, pc14, r, zMax))) {
                                 return true;
                              }
                           }

                           double ext = 8.0 * Math.abs(r0) + 8.5 * Math.abs(r1) + 8.0 * Math.abs(r2);

                           for (int k = 0; k < count; k++) {
                              int o = 3 * k;
                              double x = origins[o] - ex;
                              double y = origins[o + 1] - ey;
                              double z = origins[o + 2] - ez;
                              double h = y + 17.0 - eyeY;
                              if (!(h <= 0.0)) {
                                 double rx = h / above;
                                 if (rx >= 1.0) {
                                    return false;
                                 }

                                 double zMax = -(r0 * (x + 8.0) + r1 * (y + 8.5) + r2 * (z + 8.0) + r3) + ext;
                                 if (!(zMax <= 0.0) && !passes(pt10, pt14, pc10, pc14, rx, zMax)) {
                                    return false;
                                 }
                              }
                           }

                           return true;
                        }
                     } else {
                        return false;
                     }
                  }
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      }
   }

   private static boolean passes(double pt10, double pt14, double pc10, double pc14, double r, double z) {
      double terrain = -pt10 + pt14 / z;
      double cloud = -pc10 + pc14 * r / z;
      return cloud - terrain >= 1.0E-5;
   }

   private static double farther(double row, double a, double b) {
      return Math.max(-row * a, -row * b);
   }

   public static String counts() {
      return lateFrames + " frames kept, " + earlyFrames + " drawn before the terrain";
   }

   public static String finishRow() {
      String f = "," + (abOff ? 0 : 1) + "," + (lateFrames - rowLate) + "," + (earlyFrames - rowEarly);
      rowLate = lateFrames;
      rowEarly = earlyFrames;
      abRow = abRow + 1 & 7;
      abOff = (150 >>> abRow & 1) == 0;
      return f;
   }
}
