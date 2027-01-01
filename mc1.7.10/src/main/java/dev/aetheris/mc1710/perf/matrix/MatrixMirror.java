package dev.aetheris.mc1710.perf.matrix;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.util.Arrays;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.GL11;

public final class MatrixMirror {
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.matrixCheck");
   public static final double EPSILON = 2.0E-4;
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final int MODELVIEW = 5888;
   private static final int PROJECTION = 5889;
   public static boolean recording;
   public static boolean valid;
   public static boolean inPerspective;
   public static boolean abOff;
   private static int mode = 5888;
   private static int modelviewDepth;
   private static int projectionDepth;
   private static final double[] modelview = new double[16];
   private static final double[] projection = new double[16];
   private static final double[] scratch = new double[16];
   private static boolean viewportKnown;
   private static int viewportX;
   private static int viewportY;
   private static int viewportWidth;
   private static int viewportHeight;
   private static final FloatBuffer CHECK_FLOATS = CHECK ? ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer() : null;
   private static final IntBuffer CHECK_INTS = CHECK ? ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asIntBuffer() : null;
   private static long served;
   private static long fallbacks;
   private static int mismatches;
   private static long lastReport;

   private MatrixMirror() {
   }

   public static void begin() {
      recording = true;
      valid = false;
   }

   public static void end() {
      if (recording) {
         recording = false;
         valid = true;
         modelviewDepth = 0;
         projectionDepth = 0;
      }
   }

   public static void unmodelled() {
      if (recording) {
         recording = false;
         valid = false;
      } else {
         changed();
      }
   }

   public static void changed() {
      if (valid && depth() == 0 && (mode == 5888 || mode == 5889)) {
         valid = false;
      }
   }

   public static void push() {
      if (recording) {
         unmodelled();
      } else if (valid) {
         if (mode == 5888) {
            modelviewDepth++;
         } else if (mode == 5889) {
            projectionDepth++;
         }
      }
   }

   public static void pop() {
      if (recording) {
         unmodelled();
      } else if (valid && (mode == 5888 || mode == 5889)) {
         if (depth() == 0) {
            valid = false;
         } else if (mode == 5888) {
            modelviewDepth--;
         } else {
            projectionDepth--;
         }
      }
   }

   private static int depth() {
      return mode == 5888 ? modelviewDepth : (mode == 5889 ? projectionDepth : 0);
   }

   private static boolean current() {
      return valid && !abOff && modelviewDepth == 0 && projectionDepth == 0;
   }

   public static void viewport(int x, int y, int width, int height) {
      viewportKnown = true;
      viewportX = x;
      viewportY = y;
      viewportWidth = width;
      viewportHeight = height;
   }

   public static void matrixMode(int m) {
      mode = m;
   }

   private static double[] target() {
      return mode == 5889 ? projection : (mode == 5888 ? modelview : null);
   }

   public static void loadIdentity() {
      double[] m = target();
      if (m != null) {
         Arrays.fill(m, 0.0);
         m[0] = 1.0;
         m[5] = 1.0;
         m[10] = 1.0;
         m[15] = 1.0;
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

   public static void rotate(double angleDeg, double x, double y, double z) {
      double[] m = target();
      if (m != null) {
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

   public static void getFloat(int pname, FloatBuffer out) {
      double[] src = pname == 2982 ? modelview : (pname == 2983 ? projection : null);
      if (current() && src != null) {
         int base = out.position();

         for (int i = 0; i < 16; i++) {
            out.put(base + i, (float)src[i]);
         }

         served++;
         if (CHECK) {
            verifyMatrix(pname, src);
         }
      } else {
         fallbacks++;
         GL11.glGetFloat(pname, out);
      }
   }

   public static void getInteger(int pname, IntBuffer out) {
      if (current() && viewportKnown && pname == 2978) {
         int base = out.position();
         out.put(base, viewportX);
         out.put(base + 1, viewportY);
         out.put(base + 2, viewportWidth);
         out.put(base + 3, viewportHeight);
         served++;
         if (CHECK) {
            CHECK_INTS.clear();
            GL11.glGetInteger(2978, CHECK_INTS);

            for (int i = 0; i < 4; i++) {
               if (CHECK_INTS.get(i) != out.get(base + i)) {
                  mismatch("viewport", Math.abs(CHECK_INTS.get(i) - out.get(base + i)));
                  break;
               }
            }

            report();
         }
      } else {
         fallbacks++;
         GL11.glGetInteger(pname, out);
      }
   }

   private static void verifyMatrix(int pname, double[] src) {
      CHECK_FLOATS.clear();
      GL11.glGetFloat(pname, CHECK_FLOATS);
      double worst = 0.0;

      for (int i = 0; i < 16; i++) {
         worst = Math.max(worst, Math.abs(CHECK_FLOATS.get(i) - src[i]));
      }

      if (worst > 2.0E-4) {
         mismatch(pname == 2982 ? "modelview" : "projection", worst);
      }

      report();
   }

   private static void mismatch(String what, double by) {
      if (mismatches++ < 20) {
         LOGGER.warn("[matrices] {} differs from GL by {}", what, by);
      }
   }

   private static void report() {
      long now = System.nanoTime();
      if (now - lastReport > 10000000000L) {
         lastReport = now;
         LOGGER.info("[matrices] check: {} reads answered, {} from GL, {} differed", served, fallbacks, mismatches);
      }
   }
}
