package dev.aetheris.mc189.perf.alloc;

import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_59676445;
import net.minecraft.unmapped.C_60973827;

public final class ScaledResolutions {
   private static C_43718703 cached;
   private static int width = -1;
   private static int height = -1;
   private static int guiScale = -1;
   private static boolean unicode;
   private static C_60973827 frustum;

   private ScaledResolutions() {
   }

   public static C_43718703 get(Minecraft mc) {
      boolean uni = mc.m_51603172();
      if (cached == null || width != mc.f_31800787 || height != mc.f_74192110 || guiScale != mc.f_58088711.f_16434998 || unicode != uni) {
         cached = new C_43718703(mc);
         width = mc.f_31800787;
         height = mc.f_74192110;
         guiScale = mc.f_58088711.f_16434998;
         unicode = uni;
      }

      return cached;
   }

   public static C_60973827 worldFrustum() {
      if (frustum == null) {
         frustum = new C_60973827(C_59676445.m_47060041());
      }

      return frustum;
   }
}
