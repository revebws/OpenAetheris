package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc189.video.Antialiasing;
import net.minecraft.client.Minecraft;

final class PresentOptions {
   private static int vsync = -1;
   private static int tearing = -1;
   private static int latency = -1;

   private PresentOptions() {
   }

   static void apply(ArcRenderer r) {
      Minecraft mc = Minecraft.m_20213497();
      AetherisCore core = AetherisCore.get();
      if (r != null && mc.f_58088711 != null && core != null) {
         VideoSettings v = core.modules.video;
         int wantVsync = mc.f_58088711.f_70387569 ? 1 : 0;
         int wantTearing = v.tearing.get() ? 1 : 0;
         int wantLatency = v.frameLatency.getInt();
         if (wantVsync != vsync && r.tune(7, wantVsync)) {
            vsync = wantVsync;
         }

         if (wantTearing != tearing && r.tune(8, wantTearing)) {
            tearing = wantTearing;
         }

         if (wantLatency != latency && r.tune(9, wantLatency)) {
            latency = wantLatency;
         }

         Antialiasing.applyArc(r);
      }
   }

   static void reset() {
      latency = -1;
      tearing = -1;
      vsync = -1;
      Antialiasing.resetArc();
   }
}
