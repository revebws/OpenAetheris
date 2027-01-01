package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;
import java.util.Arrays;

public final class RotAxis {
   public static final boolean ON = Opt.enabled("rotaxis");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.rotAxisCheck");
   static boolean on = ON;
   private static boolean abOn = true;
   private static boolean pairOn = true;
   private static long checked;
   private static long numDiff;
   private static long bitDiff;
   private static int logs;

   private RotAxis() {
   }

   private static void update() {
      on = ON && abOn && pairOn;
   }

   static void ab(boolean want) {
      abOn = want;
      update();
   }

   public static void pair(boolean want) {
      pairOn = want;
      update();
   }

   static void check(int axis, double c, double s, double m00, double m01, double m02, double m10, double m11, double m12, double m20, double m21, double m22) {
      double[] full = new double[9];
      double[] fast = new double[9];
      row(axis, c, s, m00, m01, m02, full, fast, 0);
      row(axis, c, s, m10, m11, m12, full, fast, 3);
      row(axis, c, s, m20, m21, m22, full, fast, 6);
      checked++;
      boolean num = false;
      boolean bits = false;

      for (int i = 0; i < 9; i++) {
         num |= full[i] != fast[i];
         bits |= Double.doubleToRawLongBits(full[i]) != Double.doubleToRawLongBits(fast[i]);
      }

      if (num) {
         numDiff++;
         if (logs < 10) {
            logs++;
            AetherisClient.LOGGER.warn("[rotaxis] check: axis {} c {} s {}: full {} short {}", axis, c, s, Arrays.toString(full), Arrays.toString(fast));
         }
      } else if (bits) {
         bitDiff++;
      }
   }

   private static void row(int axis, double c, double s, double a0, double a1, double a2, double[] full, double[] fast, int o) {
      double r00;
      double r01;
      double r02;
      double r10;
      double r11;
      double r12;
      double r20;
      double r21;
      double r22;
      if (axis == 2) {
         r00 = c;
         r01 = -s;
         r02 = 0.0;
         r10 = s;
         r11 = c;
         r12 = 0.0;
         r20 = 0.0;
         r21 = 0.0;
         r22 = 1.0;
         fast[o] = a0 * c + a1 * s;
         fast[o + 1] = a0 * -s + a1 * c;
         fast[o + 2] = a2;
      } else if (axis == 1) {
         r00 = c;
         r01 = 0.0;
         r02 = s;
         r10 = 0.0;
         r11 = 1.0;
         r12 = 0.0;
         r20 = -s;
         r21 = 0.0;
         r22 = c;
         fast[o] = a0 * c + a2 * -s;
         fast[o + 1] = a1;
         fast[o + 2] = a0 * s + a2 * c;
      } else {
         r00 = 1.0;
         r01 = 0.0;
         r02 = 0.0;
         r10 = 0.0;
         r11 = c;
         r12 = -s;
         r20 = 0.0;
         r21 = s;
         r22 = c;
         fast[o] = a0;
         fast[o + 1] = a1 * c + a2 * s;
         fast[o + 2] = a1 * -s + a2 * c;
      }

      full[o] = a0 * r00 + a1 * r10 + a2 * r20;
      full[o + 1] = a0 * r01 + a1 * r11 + a2 * r21;
      full[o + 2] = a0 * r02 + a1 * r12 + a2 * r22;
   }

   public static String finishRow() {
      String f = "," + (on ? 1 : 0) + "," + checked + "," + numDiff + "," + bitDiff;
      checked = 0L;
      numDiff = 0L;
      bitDiff = 0L;
      return f;
   }
}
