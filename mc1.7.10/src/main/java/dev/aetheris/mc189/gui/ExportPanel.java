package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.compat.OverlayState;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.replay.ExportJob;
import dev.aetheris.mc189.replay.ExportSize;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16155876;
import org.lwjgl.opengl.Display;

public final class ExportPanel {
   private static final float W = 288.0F;
   private static final float H = 122.0F;
   private static final float EDGE = 24.0F;
   public static Runnable testDrawn;

   private ExportPanel() {
   }

   public static void over(Minecraft mc, ExportJob job) {
      into(mc, job, 0);
   }

   public static void into(Minecraft mc, ExportJob job, int framebuffer) {
      boolean window = framebuffer == 0 && !ArcFrame.full();
      int w = window ? ExportSize.shownWidth(mc.f_31800787) : mc.f_31800787;
      int h = window ? ExportSize.shownHeight(mc.f_74192110) : mc.f_74192110;
      if (w >= 1 && h >= 1) {
         float shown = window ? 1.0F : shown(w, h, Display.getWidth(), Display.getHeight());
         float scale = scale(w * shown, h * shown) / shown;
         if (!ArcFrame.full() && C_16155876.m_16091954()) {
            C_16155876.m_06725793(C_16155876.f_84571442, framebuffer);
         }

         OverlayState.begin(w, h, scale);
         Paint p = Paint.get();
         p.begin(scale);
         draw(p, w / scale, h / scale, job.progress(), job.line());
         p.flush();
         if (testDrawn != null && framebuffer == 0) {
            testDrawn.run();
         }

         OverlayState.end();
      }
   }

   static float shown(int width, int height, int windowWidth, int windowHeight) {
      return windowWidth >= 1 && windowHeight >= 1 ? Math.min((float)windowWidth / width, (float)windowHeight / height) : 1.0F;
   }

   static float scale(float width, float height) {
      float room = Math.min(width / 304.0F, height / 138.0F);
      return Math.min(ScaledScreen.scaleFor(Math.round(width), Math.round(height)), room);
   }

   static void draw(Paint p, float width, float height, float progress, String line) {
      float s = p.scale();
      float x = Math.round((width - 288.0F) / 2.0F * s) / s;
      float y = Math.round((height - 122.0F) / 2.0F * s) / s;
      p.shadow(x, y, 288.0F, 122.0F, 14.0F, 32.0F, -1711276032);
      p.round(x, y, 288.0F, 122.0F, 14.0F, -99873261);
      p.stroke(x, y, 288.0F, 122.0F, 14.0F, 1.0F, 620756991);
      p.textCentre((int)(progress * 100.0F) + "%", x + 144.0F, y + 40.0F, 34.0F, 1, -1512463);
      float bar = 240.0F;
      p.round(x + 24.0F, y + 70.0F, bar, 6.0F, 3.0F, -14209994);
      if (progress > 0.0F) {
         p.round(x + 24.0F, y + 70.0F, Math.max(6.0F, bar * Math.min(1.0F, progress)), 6.0F, 3.0F, -9667073);
      }

      p.textCentre(p.fit(line, 264.0F, 12.5F, 0), x + 144.0F, y + 97.0F, 12.5F, 0, -1512463);
   }
}
