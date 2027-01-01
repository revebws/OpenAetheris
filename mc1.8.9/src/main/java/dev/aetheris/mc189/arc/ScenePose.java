package dev.aetheris.mc189.arc;

import java.util.Arrays;
import net.minecraft.unmapped.C_45510667;

final class ScenePose {
   static final int CHILD = 1;
   static final int RIDING = 2;
   static final int SNEAK = 4;
   static final int SNEAK_POSE = 8;
   static final int BOW = 16;
   static final int HOLDS = 32;
   static final int BLOCKS = 64;
   static final int BLOCKS_17 = 128;
   static final int FLIP = 256;
   static final int NO_CULL = 512;
   static final int ROOT = 0;
   static final int HEAD = 1;
   static final int BODY = 2;
   static final int ARM_R = 3;
   static final int ARM_L = 4;
   static final int LEG_R = 5;
   static final int LEG_L = 6;
   static final int ARM_R_SLIM = 7;
   static final int ARM_L_SLIM = 8;
   static final int HELD = 9;
   static final int HELD_SLIM = 10;
   static final int WORN = 11;
   static final int CAPE = 12;
   static final int HAT = 13;
   private static final String[] BONE_NAMES = new String[]{
      "root",
      "head",
      "body",
      "right arm",
      "left arm",
      "right leg",
      "left leg",
      "slim right arm",
      "slim left arm",
      "held item",
      "held item, slim",
      "worn",
      "cape",
      "hat"
   };
   static final int POS = 0;
   static final int FLAGS = 3;
   static final int MOVE = 4;
   static final int LIGHT = 7;
   static final int YAW = 8;
   static final int HEAD_YAW = 10;
   static final int PITCH = 12;
   static final int SWING = 14;
   static final int LIMB = 16;
   static final int AMOUNT = 17;
   static final int AGE = 19;
   static final int SCALE = 20;
   static final int DEATH = 21;
   static final int OVERLAY = 22;
   static final int CAPE_INDEX = 23;
   static final int BOX_MIN = 24;
   static final int RANGE = 27;
   static final int BOX_SIZE = 28;
   static final int SECTION = 31;
   private static final float PI = (float) Math.PI;
   private static final float DEG = 180.0F / (float)Math.PI;

   private ScenePose() {
   }

   private static float f(int[] a, int i) {
      return Float.intBitsToFloat(a[i]);
   }

   static void matrix(int[] e, int o, int[] cape, int c, int bone, float t, double[] m) {
      int flags = e[o + 3];
      float body = f(e, o + 8) + t * f(e, o + 8 + 1);
      identity(m);
      rotate(m, 180.0F - body, 1);
      float death = f(e, o + 21);
      if ((flags & 256) != 0) {
         translate(m, 0.0, death + 0.1F, 0.0);
         rotate(m, 180.0F, 2);
      } else if (death > 0.0F) {
         float fall = (death + t - 1.0F) / 20.0F * 1.6F;
         fall = C_45510667.m_51290972(fall);
         if (fall > 1.0F) {
            fall = 1.0F;
         }

         rotate(m, fall * 90.0F, 2);
      }

      scale(m, -1.0, -1.0, 1.0);
      float scale = f(e, o + 20);
      if (scale != 1.0F) {
         scale(m, scale, scale, scale);
      }

      translate(m, 0.0, -1.5078125, 0.0);
      if (bone != 0) {
         if (bone == 12) {
            cape(m, flags, cape, c, t);
         } else {
            float net = f(e, o + 10) + t * f(e, o + 10 + 1) - body;
            float pitch = f(e, o + 12) + f(e, o + 12 + 1) * t;
            boolean child = (flags & 1) != 0;
            boolean sneaks = (flags & 4) != 0;
            boolean pose = (flags & 8) != 0;
            float az = 0.0F;
            float px = 0.0F;
            float py = 0.0F;
            float pz = 0.0F;
            float headX = pitch / (180.0F / (float)Math.PI);
            float headY = net / (180.0F / (float)Math.PI);
            float ax;
            float ay;
            if (bone != 1 && bone != 13 && bone != 11) {
               float swing = f(e, o + 14) + f(e, o + 14 + 1) * t;
               float amount = f(e, o + 17) + (f(e, o + 17 + 1) - f(e, o + 17)) * t;
               float limb = f(e, o + 16) - f(e, o + 17 + 1) * (1.0F - t);
               if (child) {
                  limb *= 3.0F;
               }

               if (amount > 1.0F) {
                  amount = 1.0F;
               }

               float turn = C_45510667.m_61414107(C_45510667.m_51290972(swing) * (float) Math.PI * 2.0F) * 0.2F;
               boolean right = bone == 5 || bone == 3 || bone == 7 || bone == 9 || bone == 10;
               if (bone == 2) {
                  ax = pose ? 0.5F : 0.0F;
                  ay = turn;
               } else if (bone != 5 && bone != 6) {
                  ax = C_45510667.m_64246150(right ? limb * 0.6662F + (float) Math.PI : limb * 0.6662F) * 2.0F * amount * 0.5F;
                  ay = 0.0F;
                  if ((flags & 2) != 0) {
                     ax += (float) (-Math.PI / 5);
                  }

                  int holds = (flags & 64) != 0 ? 3 : ((flags & 32) != 0 ? 1 : 0);
                  if (right && holds != 0) {
                     ax = ax * 0.5F - (float) (Math.PI / 10) * holds;
                     if (holds == 3) {
                        ay = (float) (-Math.PI / 6);
                     }
                  }

                  boolean slim = bone == 7 || bone == 8 || bone == 10;
                  py = slim ? 2.5F : 2.0F;
                  float s = C_45510667.m_61414107(turn);
                  float k = C_45510667.m_64246150(turn);
                  if (right) {
                     pz = s * 5.0F;
                     px = -k * 5.0F;
                     ay += turn;
                     float q = 1.0F - swing;
                     q *= q;
                     q *= q;
                     q = 1.0F - q;
                     float g = C_45510667.m_61414107(q * (float) Math.PI);
                     float h = C_45510667.m_61414107(swing * (float) Math.PI) * -(headX - 0.7F) * 0.75F;
                     ax = (float)(ax - (g * 1.2 + h));
                     ay += turn * 2.0F;
                     az += C_45510667.m_61414107(swing * (float) Math.PI) * -0.4F;
                  } else {
                     pz = -s * 5.0F;
                     px = k * 5.0F;
                     ay += turn;
                     ax += turn;
                  }

                  if (pose) {
                     ax += 0.4F;
                  }

                  float age = f(e, o + 19) + t;
                  float swayZ = C_45510667.m_64246150(age * 0.09F) * 0.05F + 0.05F;
                  float swayX = C_45510667.m_61414107(age * 0.067F) * 0.05F;
                  if ((flags & 16) != 0) {
                     az = 0.0F;
                     ay = right ? -0.1F + headY : 0.1F + headY + 0.4F;
                     ax = (float) (-Math.PI / 2) + headX;
                  }

                  az = right ? az + swayZ : az - swayZ;
                  ax = right ? ax + swayX : ax - swayX;
                  if (right && (flags & 128) != 0) {
                     ay += (float) (Math.PI / 6);
                  }
               } else {
                  ax = C_45510667.m_64246150(right ? limb * 0.6662F : limb * 0.6662F + (float) Math.PI) * 1.4F * amount;
                  ay = 0.0F;
                  if ((flags & 2) != 0) {
                     ax = (float) (-Math.PI * 2.0 / 5.0);
                     ay = right ? (float) (Math.PI / 10) : (float) (-Math.PI / 10);
                  }

                  px = right ? -1.9F : 1.9F;
                  py = pose ? 9.0F : 12.0F;
                  pz = pose ? 4.0F : 0.1F;
               }
            } else {
               ax = headX;
               ay = headY;
               py = pose ? 1.0F : 0.0F;
            }

            if (bone != 9 && bone != 10) {
               if (bone == 11) {
                  if (sneaks) {
                     translate(m, 0.0, 0.2F, 0.0);
                  }

                  if (child) {
                     scale(m, 0.7F, 0.7F, 0.7F);
                     translate(m, 0.0, 1.0, 0.0);
                  }
               } else if (child) {
                  float sx = bone == 1 ? 0.75F : 0.5F;
                  scale(m, sx, sx, sx);
                  translate(m, 0.0, bone == 1 ? 1.0 : 1.5, 0.0);
               } else if (sneaks) {
                  translate(m, 0.0, 0.2F, 0.0);
               }
            } else {
               if (child) {
                  translate(m, 0.0, 0.625, 0.0);
                  rotate(m, 20.0F, 0);
                  scale(m, 0.5, 0.5, 0.5);
               }

               if (bone == 10) {
                  px++;
               }
            }

            translate(m, px * 0.0625F, py * 0.0625F, pz * 0.0625F);
            if (az != 0.0F) {
               rotate(m, az * (180.0F / (float)Math.PI), 2);
            }

            if (ay != 0.0F) {
               rotate(m, ay * (180.0F / (float)Math.PI), 1);
            }

            if (ax != 0.0F) {
               rotate(m, ax * (180.0F / (float)Math.PI), 0);
            }
         }
      }
   }

   private static void cape(double[] m, int flags, int[] a, int c, float t) {
      translate(m, 0.0, 0.0, 0.125);
      double x = f(a, c) + (double)f(a, c + 4) * t;
      double y = f(a, c + 1) + (double)f(a, c + 5) * t;
      double z = f(a, c + 2) + (double)f(a, c + 6) * t;
      float yaw = f(a, c + 3) + f(a, c + 7) * t;
      double s = C_45510667.m_61414107(yaw * (float) Math.PI / 180.0F);
      double k = -C_45510667.m_64246150(yaw * (float) Math.PI / 180.0F);
      float lift = C_45510667.m_08389758((float)y * 10.0F, -6.0F, 32.0F);
      float back = (float)(x * s + z * k) * 100.0F;
      float side = (float)(x * k - z * s) * 100.0F;
      if (back < 0.0F) {
         back = 0.0F;
      }

      float bob = f(a, c + 10) + (f(a, c + 11) - f(a, c + 10)) * t;
      lift += C_45510667.m_61414107((f(a, c + 8) + (f(a, c + 9) - f(a, c + 8)) * t) * 6.0F) * 32.0F * bob;
      boolean sneaks = (flags & 4) != 0;
      if (sneaks) {
         lift += 25.0F;
      }

      rotate(m, 6.0F + back / 2.0F + lift, 0);
      rotate(m, side / 2.0F, 2);
      rotate(m, -side / 2.0F, 1);
      rotate(m, 180.0F, 1);
      translate(m, 0.0, sneaks ? 0.125 : 0.0, 0.0);
   }

   static void identity(double[] m) {
      Arrays.fill(m, 0, 12, 0.0);
      m[0] = 1.0;
      m[5] = 1.0;
      m[10] = 1.0;
   }

   private static void translate(double[] m, double x, double y, double z) {
      m[3] += m[0] * x + m[1] * y + m[2] * z;
      m[7] += m[4] * x + m[5] * y + m[6] * z;
      m[11] += m[8] * x + m[9] * y + m[10] * z;
   }

   private static void scale(double[] m, double x, double y, double z) {
      for (int i = 0; i < 12; i += 4) {
         m[i] *= x;
         m[i + 1] = m[i + 1] * y;
         m[i + 2] = m[i + 2] * z;
      }
   }

   private static void rotate(double[] m, float degrees, int axis) {
      double a = Math.toRadians(degrees);
      double c = Math.cos(a);
      double s = Math.sin(a);
      int i = (axis + 1) % 3;
      int j = (axis + 2) % 3;

      for (int r = 0; r < 12; r += 4) {
         double p = m[r + i];
         double q = m[r + j];
         m[r + i] = p * c + q * s;
         m[r + j] = q * c - p * s;
      }
   }

   static boolean relative(double[] a, double[] b, double[] out) {
      double c0 = a[5] * a[10] - a[6] * a[9];
      double c1 = a[6] * a[8] - a[4] * a[10];
      double c2 = a[4] * a[9] - a[5] * a[8];
      double det = a[0] * c0 + a[1] * c1 + a[2] * c2;
      if (!(Math.abs(det) > 1.0E-9)) {
         return false;
      } else {
         double d = 1.0 / det;
         double i00 = c0 * d;
         double i01 = (a[2] * a[9] - a[1] * a[10]) * d;
         double i02 = (a[1] * a[6] - a[2] * a[5]) * d;
         double i10 = c1 * d;
         double i11 = (a[0] * a[10] - a[2] * a[8]) * d;
         double i12 = (a[2] * a[4] - a[0] * a[6]) * d;
         double i20 = c2 * d;
         double i21 = (a[1] * a[8] - a[0] * a[9]) * d;
         double i22 = (a[0] * a[5] - a[1] * a[4]) * d;

         for (int k = 0; k < 4; k++) {
            double x = b[k] - (k == 3 ? a[3] : 0.0);
            double y = b[4 + k] - (k == 3 ? a[7] : 0.0);
            double z = b[8 + k] - (k == 3 ? a[11] : 0.0);
            out[k] = i00 * x + i01 * y + i02 * z;
            out[4 + k] = i10 * x + i11 * y + i12 * z;
            out[8 + k] = i20 * x + i21 * y + i22 * z;
         }

         return true;
      }
   }

   static String boneName(int bone) {
      return bone < BONE_NAMES.length ? BONE_NAMES[bone] : "bone " + bone;
   }

   static void product(double[] a, int[] w, int at, double[] out) {
      for (int r = 0; r < 12; r += 4) {
         for (int k = 0; k < 4; k++) {
            out[r + k] = a[r] * f(w, at + k) + a[r + 1] * f(w, at + 4 + k) + a[r + 2] * f(w, at + 8 + k) + (k == 3 ? a[r + 3] : 0.0);
         }
      }
   }
}
