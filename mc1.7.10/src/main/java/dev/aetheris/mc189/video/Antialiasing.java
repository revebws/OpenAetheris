package dev.aetheris.mc189.video;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.compat.CompatRecorder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GLContext;

public final class Antialiasing {
   private static final int GL_RGBA8 = 32856;
   private static final int GL_DEPTH24_STENCIL8 = 35056;
   private static boolean on;
   private static boolean onArc;
   private static int arcAsked = -1;
   private static int arcWidth;
   private static int arcHeight;
   private static int arcCheckIn;
   public static int arcSamples;
   private static int fbo;
   private static int colorRb;
   private static int depthRb;
   private static int fboWidth;
   private static int fboHeight;
   private static int fboSamples;
   private static int glMaxSamples = -1;
   private static boolean glFailed;
   public static long worlds;
   public static int lastSamples;

   private Antialiasing() {
   }

   public static int wantedSamples() {
      AetherisCore core = AetherisCore.get();
      int step = core == null ? 0 : core.modules.video.antialiasing.getInt();
      return step <= 0 ? 0 : 1 << Math.min(3, step);
   }

   public static void applyArc(ArcRenderer r) {
      int want = wantedSamples();
      Minecraft mc = Minecraft.m_20213497();
      if (mc.f_31800787 != arcWidth || mc.f_74192110 != arcHeight) {
         arcWidth = mc.f_31800787;
         arcHeight = mc.f_74192110;
         arcCheckIn = 10;
         if (arcSamples < want) {
            arcAsked = -1;
         }
      }

      if (want == arcAsked) {
         if (arcSamples > 0 && arcCheckIn > 0 && --arcCheckIn == 0) {
            String now = r.describe();
            int at = now == null ? -1 : now.indexOf("msaa off (");
            if (at >= 0) {
               AetherisClient.LOGGER.warn("[arc] antialiasing {}x is off: the graphics card had no memory for it at {}x{}", arcSamples, arcWidth, arcHeight);
               arcSamples = 0;
               VideoSettings.antialiasingInUse(want, 0);
            }
         }
      } else {
         arcAsked = want;
         arcCheckIn = 10;
         int n = want;
         boolean ok = false;

         while (n >= 2 && !(ok = r.tune(10, n))) {
            n /= 2;
         }

         if (!ok) {
            r.tune(10, 1L);
         }

         arcSamples = ok ? n : 0;
         VideoSettings.antialiasingInUse(want, arcSamples);
         if (arcSamples != want) {
            AetherisClient.LOGGER
               .warn("[arc] antialiasing {}x is not possible on this graphics card: {} in use", want, arcSamples == 0 ? "none" : arcSamples + "x");
         }
      }
   }

   public static void resetArc() {
      arcAsked = -1;
      arcSamples = 0;
   }

   public static void beginWorld(Minecraft mc) {
      if (!on) {
         int want = wantedSamples();
         if (CompatRecorder.full()) {
            if (want >= 2 && arcSamples >= 2 && CompatRecorder.multisample(true)) {
               on = true;
               onArc = true;
               lastSamples = arcSamples;
               worlds++;
            }
         } else if (want >= 2 && !ArcFrame.replaced) {
            int w = mc.f_31800787;
            int h = mc.f_74192110;
            int n = Math.min(want, maxSamples());
            if (n < 2) {
               VideoSettings.antialiasingInUse(want, 0);
            }

            if (n >= 2 && w > 0 && h > 0) {
               CompatRecorder.barrier();
               boolean made = ensureGl(w, h, n);
               VideoSettings.antialiasingInUse(want, made ? n : 0);
               if (made) {
                  GL30.glBindFramebuffer(36160, fbo);
                  on = true;
                  onArc = false;
                  lastSamples = n;
                  worlds++;
               }
            }
         } else {
            if (fbo != 0) {
               releaseGl();
            }
         }
      }
   }

   public static void endWorld(Minecraft mc) {
      if (on) {
         on = false;
         if (onArc) {
            CompatRecorder.multisample(false);
         } else {
            CompatRecorder.barrier();
            C_06196994 main = mc.m_17688331();
            int target = C_16155876.m_16091954() && main != null ? main.f_51909452 : 0;
            boolean scissor = GL11.glIsEnabled(3089);
            if (scissor) {
               GL11.glDisable(3089);
            }

            GL30.glBindFramebuffer(36008, fbo);
            GL30.glBindFramebuffer(36009, target);
            GL30.glBlitFramebuffer(0, 0, fboWidth, fboHeight, 0, 0, fboWidth, fboHeight, 16384, 9728);
            GL30.glBindFramebuffer(36160, target);
            if (scissor) {
               GL11.glEnable(3089);
            }
         }
      }
   }

   public static boolean bindInstead(C_06196994 fb, boolean viewport) {
      if (on && !onArc && fb == Minecraft.m_20213497().m_17688331()) {
         CompatRecorder.barrier();
         GL30.glBindFramebuffer(36160, fbo);
         if (viewport) {
            GlStateManager.viewport(0, 0, fb.f_18064323, fb.f_76989541);
         }

         return true;
      } else {
         return false;
      }
   }

   private static int maxSamples() {
      if (glMaxSamples < 0) {
         ContextCapabilities caps = GLContext.getCapabilities();
         glMaxSamples = caps == null || !caps.OpenGL30 && !caps.GL_ARB_framebuffer_object ? 0 : GL11.glGetInteger(36183);
      }

      return glMaxSamples;
   }

   private static boolean ensureGl(int w, int h, int samples) {
      if (fbo != 0 && fboWidth == w && fboHeight == h && fboSamples == samples) {
         return true;
      } else if (glFailed && fboWidth == w && fboHeight == h && fboSamples == samples) {
         return false;
      } else {
         releaseGl();
         fboWidth = w;
         fboHeight = h;
         fboSamples = samples;
         int prev = GL11.glGetInteger(36006);
         fbo = GL30.glGenFramebuffers();
         colorRb = GL30.glGenRenderbuffers();
         depthRb = GL30.glGenRenderbuffers();
         GL30.glBindRenderbuffer(36161, colorRb);
         GL30.glRenderbufferStorageMultisample(36161, samples, 32856, w, h);
         GL30.glBindRenderbuffer(36161, depthRb);
         GL30.glRenderbufferStorageMultisample(36161, samples, 35056, w, h);
         GL30.glBindRenderbuffer(36161, 0);
         GL30.glBindFramebuffer(36160, fbo);
         GL30.glFramebufferRenderbuffer(36160, 36064, 36161, colorRb);
         GL30.glFramebufferRenderbuffer(36160, 33306, 36161, depthRb);
         boolean complete = GL30.glCheckFramebufferStatus(36160) == 36053;
         GL30.glBindFramebuffer(36160, prev);
         if (!complete) {
            releaseGl();
            fboWidth = w;
            fboHeight = h;
            fboSamples = samples;
            glFailed = true;
            return false;
         } else {
            glFailed = false;
            return true;
         }
      }
   }

   private static void releaseGl() {
      if (fbo != 0) {
         GL30.glDeleteFramebuffers(fbo);
         GL30.glDeleteRenderbuffers(colorRb);
         GL30.glDeleteRenderbuffers(depthRb);
      }

      depthRb = 0;
      colorRb = 0;
      fbo = 0;
      fboSamples = 0;
      fboHeight = 0;
      fboWidth = 0;
   }
}
