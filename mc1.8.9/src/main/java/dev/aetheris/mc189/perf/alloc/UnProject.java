package dev.aetheris.mc189.perf.alloc;

import dev.aetheris.mc189.AetherisClient;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_02041937;
import org.lwjgl.util.glu.GLU;

public final class UnProject {
   private static final float[] PRODUCT = new float[16];
   private static final float[] WORK = new float[16];
   private static final float[] IN = new float[4];
   private static final float[] OUT = new float[4];
   private static final boolean CHECK = Boolean.getBoolean("aetheris.diag.unprojectCheck");
   private static FloatBuffer checkOut;
   private static long checks;
   private static long differences;

   private UnProject() {
   }

   public static boolean inPlaceOfGlu(float winX, float winY, float winZ, FloatBuffer model, FloatBuffer proj, IntBuffer viewport, FloatBuffer obj) {
      return CHECK ? checked(winX, winY, winZ, model, proj, viewport, obj) : unProject(winX, winY, winZ, model, proj, viewport, obj);
   }

   private static boolean checked(float winX, float winY, float winZ, FloatBuffer model, FloatBuffer proj, IntBuffer viewport, FloatBuffer obj) {
      if (checkOut == null) {
         checkOut = C_02041937.m_39839129(3);
      }

      int op = obj.position();
      checkOut.put(0, obj.get(op)).put(1, obj.get(op + 1)).put(2, obj.get(op + 2));
      boolean lwjgl = GLU.gluUnProject(winX, winY, winZ, model, proj, viewport, checkOut);
      boolean ours = unProject(winX, winY, winZ, model, proj, viewport, obj);
      boolean same = lwjgl == ours;

      for (int i = 0; i < 3; i++) {
         same &= Float.floatToRawIntBits(checkOut.get(i)) == Float.floatToRawIntBits(obj.get(op + i));
      }

      checks++;
      if (!same && differences++ == 0L) {
         AetherisClient.LOGGER.warn("[perf] unproject check: first difference at check {}", checks);
      }

      if (checks == 1L || checks % 20000L == 0L) {
         AetherisClient.LOGGER.info("[perf] unproject check: {} checks, {} differences", checks, differences);
      }

      return ours;
   }

   public static boolean unProject(float winX, float winY, float winZ, FloatBuffer model, FloatBuffer proj, IntBuffer viewport, FloatBuffer obj) {
      float[] m = PRODUCT;
      int mp = model.position();
      int pp = proj.position();

      for (int i = 0; i < 4; i++) {
         float a0 = model.get(mp + i * 4);
         float a1 = model.get(mp + i * 4 + 1);
         float a2 = model.get(mp + i * 4 + 2);
         float a3 = model.get(mp + i * 4 + 3);

         for (int j = 0; j < 4; j++) {
            m[i * 4 + j] = a0 * proj.get(pp + j) + a1 * proj.get(pp + 4 + j) + a2 * proj.get(pp + 8 + j) + a3 * proj.get(pp + 12 + j);
         }
      }

      if (!invert(m)) {
         return false;
      } else {
         int vp = viewport.position();
         float[] in = IN;
         in[0] = (winX - viewport.get(vp)) / viewport.get(vp + 2);
         in[1] = (winY - viewport.get(vp + 1)) / viewport.get(vp + 3);
         in[0] = in[0] * 2.0F - 1.0F;
         in[1] = in[1] * 2.0F - 1.0F;
         in[2] = winZ * 2.0F - 1.0F;
         in[3] = 1.0F;
         float[] out = OUT;

         for (int i = 0; i < 4; i++) {
            out[i] = in[0] * m[i] + in[1] * m[4 + i] + in[2] * m[8 + i] + in[3] * m[12 + i];
         }

         if (out[3] == 0.0) {
            return false;
         } else {
            out[3] = 1.0F / out[3];
            int op = obj.position();
            obj.put(op, out[0] * out[3]);
            obj.put(op + 1, out[1] * out[3]);
            obj.put(op + 2, out[2] * out[3]);
            return true;
         }
      }
   }

   private static boolean invert(float[] m) {
      float[] t = WORK;
      System.arraycopy(m, 0, t, 0, 16);

      for (int k = 0; k < 16; k++) {
         m[k] = (k & 3) == k >> 2 ? 1.0F : 0.0F;
      }

      for (int i = 0; i < 4; i++) {
         int swap = i;

         for (int j = i + 1; j < 4; j++) {
            if (Math.abs(t[j * 4 + i]) > Math.abs(t[i * 4 + i])) {
               swap = j;
            }
         }

         if (swap != i) {
            for (int k = 0; k < 4; k++) {
               float x = t[i * 4 + k];
               t[i * 4 + k] = t[swap * 4 + k];
               t[swap * 4 + k] = x;
               x = m[i * 4 + k];
               m[i * 4 + k] = m[swap * 4 + k];
               m[swap * 4 + k] = x;
            }
         }

         if (t[i * 4 + i] == 0.0F) {
            return false;
         }

         float d = t[i * 4 + i];

         for (int k = 0; k < 4; k++) {
            t[i * 4 + k] = t[i * 4 + k] / d;
            m[i * 4 + k] = m[i * 4 + k] / d;
         }

         for (int jx = 0; jx < 4; jx++) {
            if (jx != i) {
               float f = t[jx * 4 + i];

               for (int k = 0; k < 4; k++) {
                  t[jx * 4 + k] = t[jx * 4 + k] - t[i * 4 + k] * f;
                  m[jx * 4 + k] = m[jx * 4 + k] - m[i * 4 + k] * f;
               }
            }
         }
      }

      return true;
   }
}
