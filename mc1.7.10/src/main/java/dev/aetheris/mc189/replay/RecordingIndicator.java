package dev.aetheris.mc189.replay;

import dev.aetheris.core.AetherisCore;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_29058632;

public final class RecordingIndicator {
   private RecordingIndicator() {
   }

   public static void draw(Minecraft mc, AetherisCore core) {
      if (!mc.f_58088711.f_06955029 && Replay.session() == null) {
         ScaledResolution res = new ScaledResolution(mc);
         C_23014920 font = mc.f_21497584;
         long ms = Recorder.recordedMillis();
         String notice = Recorder.notice();
         if (notice != null) {
            int y = ms >= 0L && core.modules.recording.indicator.get() ? 16 : 5;
            font.m_27673420(notice, res.m_39119333() - font.m_09235706(notice) - 6, y, -1);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         }

         if (ms >= 0L && core.modules.recording.indicator.get()) {
            String text = format(ms);
            int w = font.m_09235706(text);
            int x = res.m_39119333() - w - 6;
            int y = 5;
            boolean on = ms / 600L % 2L == 0L || ms < 1200L;
            if (on) {
               C_29058632.m_57734177(x - 8, y + 1, x - 3, y + 6, -1750963);
               C_29058632.m_57734177(x - 9, y + 2, x - 2, y + 5, -1750963);
            }

            font.m_27673420(text, x, y, -1);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         }
      }
   }

   public static String format(long ms) {
      long s = ms / 1000L;
      long h = s / 3600L;
      long m = s / 60L % 60L;
      long sec = s % 60L;
      return h > 0L ? String.format("%d:%02d:%02d", h, m, sec) : String.format("%d:%02d", m, sec);
   }
}
