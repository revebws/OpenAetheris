package dev.aetheris.mc189.perf.matrix;

import dev.aetheris.mc189.AetherisClient;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import org.lwjgl.opengl.GL11;

public final class MatrixMirror {
   public static final boolean CHECK = Boolean.getBoolean("aetheris.matrixcheck");
   public static final double EPSILON = 2.0E-4;
   private static final int MODELVIEW = 5888;
   private static final int PROJECTION = 5889;
   public static boolean recording;
   public static boolean valid;
   private static int mode = 5888;
   private static boolean seenPerspective;
   private static final double[] modelview = new double[16];
   private static final double[] projection = new double[16];
   private static final double[] scratch = new double[16];
   private static final FloatBuffer CHECK_BUF = CHECK ? ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer() : null;
   private static int mismatches;
   private static int checked;

   private MatrixMirror() {
   }

   public static void begin() {
      recording = true;
      valid = false;
      seenPerspective = false;
      mode = 5888;
   }

   public static void end() {
      recording = false;
      valid = seenPerspective;
   }

   public static void abort() {
      recording = false;
      valid = false;
   }

   public static void stale() {
      valid = false;
   }

   public static void matrixMode(int m) {
      mode = m;
   }

   private static double[] target() {
      return mode == 5889 ? projection : (mode == 5888 ? modelview : null);
   }

   public static void loadIdentity() {
      double[] t = target();
      if (t != null) {
         identity(t);
      }
   }

   public static void translate(double x, double y, double z) {
      double[] m = target();
      if (m != null) {
         for (int i = 0; i < 4; i++) {
            m[12 + i] = m[12 + i] + (m[i] * x + m[4 + i] * y + m[8 + i] * z);
         }
      }
   }

   public static void scale(double x, double y, double z) {
      double[] m = target();
      if (m != null) {
         for (int i = 0; i < 4; i++) {
            m[i] *= x;
            m[4 + i] = m[4 + i] * y;
            m[8 + i] = m[8 + i] * z;
         }
      }
   }

   public static void rotate(float angleDeg, float xf, float yf, float zf) {
      double[] m = target();
      if (m != null) {
         double x = xf;
         double y = yf;
         double z = zf;
         double len = Math.sqrt(x * x + y * y + z * z);
         if (len != 0.0) {
            x /= len;
            y /= len;
            z /= len;
            double a = Math.toRadians(angleDeg);
            double c = Math.cos(a);
            double s = Math.sin(a);
            double t = 1.0 - c;
            double[] r = scratch;
            r[0] = x * x * t + c;
            r[1] = y * x * t + z * s;
            r[2] = z * x * t - y * s;
            r[3] = 0.0;
            r[4] = x * y * t - z * s;
            r[5] = y * y * t + c;
            r[6] = z * y * t + x * s;
            r[7] = 0.0;
            r[8] = x * z * t + y * s;
            r[9] = y * z * t - x * s;
            r[10] = z * z * t + c;
            r[11] = 0.0;
            r[12] = 0.0;
            r[13] = 0.0;
            r[14] = 0.0;
            r[15] = 1.0;
            multiply(m, r);
         }
      }
   }

   public static void perspective(float fovy, float aspect, float zNear, float zFar) {
      seenPerspective = true;
      double[] m = target();
      if (m != null) {
         double radians = fovy / 2.0F * Math.PI / 180.0;
         double deltaZ = zFar - zNear;
         double sine = Math.sin(radians);
         if (deltaZ != 0.0 && sine != 0.0 && aspect != 0.0F) {
            double cot = Math.cos(radians) / sine;
            double[] p = scratch;
            Arrays.fill(p, 0.0);
            p[0] = cot / aspect;
            p[5] = cot;
            p[10] = -(zFar + zNear) / deltaZ;
            p[11] = -1.0;
            p[14] = -2.0 * zNear * zFar / deltaZ;
            multiply(m, p);
         }
      }
   }

   private static void identity(double[] m) {
      Arrays.fill(m, 0.0);
      m[0] = 1.0;
      m[5] = 1.0;
      m[10] = 1.0;
      m[15] = 1.0;
   }

   private static void multiply(double[] m, double[] r) {
      double m0 = m[0];
      double m1 = m[1];
      double m2 = m[2];
      double m3 = m[3];
      double m4 = m[4];
      double m5 = m[5];
      double m6 = m[6];
      double m7 = m[7];
      double m8 = m[8];
      double m9 = m[9];
      double m10 = m[10];
      double m11 = m[11];
      double m12 = m[12];
      double m13 = m[13];
      double m14 = m[14];
      double m15 = m[15];

      for (int col = 0; col < 4; col++) {
         double r0 = r[col * 4];
         double r1 = r[col * 4 + 1];
         double r2 = r[col * 4 + 2];
         double r3 = r[col * 4 + 3];
         m[col * 4] = m0 * r0 + m4 * r1 + m8 * r2 + m12 * r3;
         m[col * 4 + 1] = m1 * r0 + m5 * r1 + m9 * r2 + m13 * r3;
         m[col * 4 + 2] = m2 * r0 + m6 * r1 + m10 * r2 + m14 * r3;
         m[col * 4 + 3] = m3 * r0 + m7 * r1 + m11 * r2 + m15 * r3;
      }
   }

   public static boolean fill(int pname, FloatBuffer out) {
      if (!valid) {
         return false;
      } else {
         double[] src = pname == 2982 ? modelview : (pname == 2983 ? projection : null);
         if (src == null) {
            return false;
         } else {
            int base = out.position();

            for (int i = 0; i < 16; i++) {
               out.put(base + i, (float)src[i]);
            }

            if (CHECK) {
               verify(pname, src);
            }

            return true;
         }
      }
   }

   public static void verifyViewport(int width, int height) {
      IntBuffer vp = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asIntBuffer();
      GL11.glGetInteger(2978, vp);
      if ((vp.get(0) != 0 || vp.get(1) != 0 || vp.get(2) != width || vp.get(3) != height) && mismatches++ < 20) {
         AetherisClient.LOGGER.warn("[matrices] viewport is {},{},{},{} but the window is {}x{}", vp.get(0), vp.get(1), vp.get(2), vp.get(3), width, height);
      }
   }

   private static void verify(int pname, double[] src) {
      CHECK_BUF.clear();
      GL11.glGetFloat(pname, CHECK_BUF);
      double worst = 0.0;

      for (int i = 0; i < 16; i++) {
         worst = Math.max(worst, Math.abs(CHECK_BUF.get(i) - src[i]));
      }

      if (worst > 2.0E-4) {
         if (mismatches++ < 20) {
            AetherisClient.LOGGER.warn("[matrices] {} matrix differs from GL by {}", pname == 2982 ? "modelview" : "projection", worst);
         }

         if (Boolean.getBoolean("aetheris.matrixcheck.assert")) {
            throw new AssertionError("matrix mirror differs from GL by " + worst);
         }
      } else if (mismatches == 0 && ++checked == 1) {
         AetherisClient.LOGGER.info("[matrices] mirror matches GL (max diff {}, tolerance {})", worst, 2.0E-4);
      }
   }
}
