package dev.aetheris.mc189.replay;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.screenshot.Screenshots;
import dev.aetheris.replay.Recording;
import dev.aetheris.replay.RecordingPicture;
import java.io.File;
import java.nio.ByteBuffer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_06196994;
import net.minecraft.unmapped.C_16155876;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GLContext;

final class RecordingPictures {
   private static final long[] AT = new long[]{60L, 1200L};
   private static final int WAIT = 5;
   private static File glDir;
   private static int glBuffer;
   private static int glFrames;
   private static int glWidth;
   private static int glHeight;

   private RecordingPictures() {
   }

   static int tick(Minecraft mc, Recording rec, long ticks, int taken) {
      if (taken < AT.length && ticks >= AT[taken] && shows(mc) && take(mc, rec)) {
         int now = taken + 1;

         while (now < AT.length && ticks >= AT[now]) {
            now++;
         }

         return now;
      } else {
         return taken;
      }
   }

   private static boolean shows(Minecraft mc) {
      return mc.f_70816363 == null && mc.f_26407825 != null && !mc.f_58088711.f_63869242;
   }

   static boolean take(Minecraft mc, Recording rec) {
      File dir = rec.dir;
      if (ArcFrame.full()) {
         return ArcFrame.requestPixels((rgba, w, h) -> write(dir, rgba, w, h, false));
      } else if (glDir == null && C_16155876.m_16091954() && GLContext.getCapabilities().OpenGL21) {
         glDir = dir;
         glFrames = 0;
         return true;
      } else {
         return false;
      }
   }

   static void frameEnds(Minecraft mc) {
      if (glDir != null) {
         if (glFrames == 0) {
            C_06196994 from = mc.m_17688331();
            glWidth = from.f_30707394;
            glHeight = from.f_78498832;
            glBuffer = GL15.glGenBuffers();
            GL15.glBindBuffer(35051, glBuffer);
            GL15.glBufferData(35051, (long)glWidth * glHeight * 4L, 35041);
            GL11.glPixelStorei(3333, 4);
            GlStateManager.bindTexture(from.f_20238287);
            GL11.glGetTexImage(3553, 0, 6408, 5121, 0L);
            GlStateManager.bindTexture(0);
            GL15.glBindBuffer(35051, 0);
         }

         if (glFrames++ >= 5) {
            File dir = glDir;
            glDir = null;
            byte[] rgba = null;
            GL15.glBindBuffer(35051, glBuffer);
            ByteBuffer pixels = GL15.glMapBuffer(35051, 35000, null);
            if (pixels != null) {
               rgba = new byte[glWidth * glHeight * 4];
               pixels.get(rgba);
               GL15.glUnmapBuffer(35051);
            }

            GL15.glBindBuffer(35051, 0);
            GL15.glDeleteBuffers(glBuffer);
            if (rgba != null) {
               write(dir, rgba, glWidth, glHeight, true);
            }
         }
      }
   }

   private static void write(File dir, byte[] rgba, int w, int h, boolean upsideDown) {
      Screenshots.submit(() -> {
         try {
            RecordingPicture.write(dir, rgba, w, h, upsideDown);
         } catch (Exception var6) {
            AetherisClient.LOGGER.info("No picture for the recording {}: {}", dir.getName(), var6.toString());
         }
      });
   }
}
