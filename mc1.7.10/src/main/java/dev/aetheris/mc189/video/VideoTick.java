package dev.aetheris.mc189.video;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc189.perf.text.SignTextCache;
import net.minecraft.client.Minecraft;

public final class VideoTick {
   private static VideoSettings.Leaves leaves;
   private static VideoSettings.FullscreenMode fullscreenMode;

   private VideoTick() {
   }

   public static void onTickEnd(Minecraft mc, AetherisCore core) {
      VideoSettings v = core.modules.video;
      ParticleFilter.refresh(v);
      TextureAnimations.refresh(v);
      SignTextCache.setTextDistance(v.signText.getInt());
      VideoSettings.Leaves now = v.leaves.get();
      if (leaves == null) {
         leaves = now;
      } else if (now != leaves) {
         leaves = now;
         if (mc.f_48619021 != null && mc.f_26407825 != null) {
            mc.f_48619021.m_12518137();
         }
      }

      VideoSettings.FullscreenMode mode = v.fullscreenMode.get();
      if (fullscreenMode == null) {
         fullscreenMode = mode;
      } else if (mode != fullscreenMode) {
         fullscreenMode = mode;
         boolean borderless = BorderlessWindow.wanted();
         if (mc.m_57789599() && !BorderlessWindow.arcNow() && BorderlessWindow.active() != borderless) {
            mc.m_87006267();
            mc.m_87006267();
         }
      }
   }
}
