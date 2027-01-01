package dev.aetheris.mc189.perf.alloc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;

public final class ScaledResolutions {
   private static ScaledResolution cached;
   private static int width = -1;
   private static int height = -1;
   private static int guiScale = -1;
   private static boolean unicode;

   private ScaledResolutions() {
   }

   public static ScaledResolution get(Minecraft mc) {
      boolean uni = mc.m_51603172();
      if (cached == null || width != mc.f_31800787 || height != mc.f_74192110 || guiScale != mc.f_58088711.f_16434998 || unicode != uni) {
         cached = new ScaledResolution(mc);
         width = mc.f_31800787;
         height = mc.f_74192110;
         guiScale = mc.f_58088711.f_16434998;
         unicode = uni;
      }

      return cached;
   }
}
