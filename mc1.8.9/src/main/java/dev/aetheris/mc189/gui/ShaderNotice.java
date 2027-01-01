package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95462098;

public final class ShaderNotice {
   private ShaderNotice() {
   }

   public static boolean reload() {
      if (!Shaders.reloadPack()) {
         return false;
      } else {
         Minecraft mc = Minecraft.m_20213497();
         if (mc.f_26407825 != null && mc.f_28235293 != null) {
            mc.f_28235293.m_20387035().m_01836522(new C_69136080("Reloading the shader pack " + Shaders.selected()));
         }

         return true;
      }
   }

   public static void onTickEnd(Minecraft mc) {
      Shaders.Notice n = Shaders.notice;
      if (n != null) {
         C_85740840 now = mc.f_70816363;
         if (now instanceof C_95462098) {
            ShadersScreen s = new ShadersScreen(now);
            s.packOff(n);
            mc.m_52715402(s);
         } else if (now instanceof ShadersScreen) {
            ((ShadersScreen)now).packOff(n);
         } else {
            if (now != null || mc.f_26407825 == null || mc.f_28235293 == null) {
               return;
            }

            C_69136080 line = new C_69136080(n.pack() == null ? n.text() : n.text() + " You can turn it on again in Video Settings, Shaders.");
            line.m_07293437().m_28212849(C_49122968.f_33915063);
            mc.f_28235293.m_20387035().m_01836522(line);
         }

         Shaders.notice = null;
         AetherisClient.LOGGER.info("[shaders] the player was told: {}", n.text());
      }
   }
}
