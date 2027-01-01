package dev.aetheris.mc189.perf.fbo;

import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_37925375;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.ARBFramebufferObject;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

public final class FboBlit {
   private static final int GL_READ_FRAMEBUFFER = 36008;
   private static final int GL_COLOR_BUFFER_BIT = 16384;
   private static final int GL_NEAREST = 9728;
   private static final int GL_LINEAR = 9729;
   private static final int GL_COLOR = 6144;
   private static final FloatBuffer BLACK = BufferUtils.createFloatBuffer(4);
   private static int blitApi = -1;

   private FboBlit() {
   }

   private static int blitApi() {
      if (blitApi < 0) {
         ContextCapabilities caps = GLContext.getCapabilities();
         blitApi = caps.OpenGL30 ? 0 : (caps.GL_ARB_framebuffer_object ? 1 : 2);
      }

      return blitApi;
   }

   public static void present(C_06196994 fb, int width, int height) {
      int type = blitApi();
      boolean blit = C_16155876.m_16091954() && type != 2 && fb.f_51909452 > 0 && fb.f_18064323 == width && fb.f_76989541 == height;
      if (!blit) {
         fb.m_00265154(width, height);
      } else {
         stateBefore(width, height);
         if (type == 0) {
            GL30.glBindFramebuffer(36008, fb.f_51909452);
            GL30.glBlitFramebuffer(0, 0, width, height, 0, 0, width, height, 16384, 9728);
            GL30.glBindFramebuffer(36008, 0);
         } else {
            ARBFramebufferObject.glBindFramebuffer(36008, fb.f_51909452);
            ARBFramebufferObject.glBlitFramebuffer(0, 0, width, height, 0, 0, width, height, 16384, 9728);
            ARBFramebufferObject.glBindFramebuffer(36008, 0);
         }

         stateAfter();
      }
   }

   public static boolean fit(C_06196994 fb, int[] place, int width, int height) {
      if (C_16155876.m_16091954() && blitApi() == 0 && fb.f_51909452 > 0) {
         stateBefore(width, height);
         GL30.glClearBuffer(6144, 0, BLACK);
         GL30.glBindFramebuffer(36008, fb.f_51909452);
         GL30.glBlitFramebuffer(0, 0, fb.f_18064323, fb.f_76989541, place[0], place[1], place[0] + place[2], place[1] + place[3], 16384, 9729);
         GL30.glBindFramebuffer(36008, 0);
         stateAfter();
         return true;
      } else {
         return false;
      }
   }

   public static void stateOnly(int width, int height) {
      stateBefore(width, height);
      stateAfter();
   }

   private static void stateBefore(int width, int height) {
      C_37925375.m_61633217(true, true, true, false);
      C_37925375.m_21251773();
      C_37925375.m_94091499(false);
      C_37925375.m_76931806(5889);
      C_37925375.m_89802155();
      C_37925375.m_80062613(0.0, width, height, 0.0, 1000.0, 3000.0);
      C_37925375.m_76931806(5888);
      C_37925375.m_89802155();
      C_37925375.m_36201038(0.0F, 0.0F, -2000.0F);
      C_37925375.m_22122865(0, 0, width, height);
      C_37925375.m_33736929();
      C_37925375.m_04437956();
      C_37925375.m_34926523();
      C_37925375.m_72824863();
      C_37925375.m_60522809();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private static void stateAfter() {
      C_37925375.m_20466433(0);
      C_37925375.m_46595713();
      C_37925375.m_94091499(true);
      C_37925375.m_61633217(true, true, true, true);
   }
}
