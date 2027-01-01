package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.perf.particle.ParticleJob;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_47540058;

final class TickWorld {
   private TickWorld() {
   }

   static void count(int[] out) {
      Minecraft mc = Minecraft.m_20213497();
      out[0] = mc.f_26407825 == null ? 0 : mc.f_26407825.f_97717459.size();
      out[1] = mc.f_26407825 == null ? 0 : mc.f_26407825.f_51003174.size();
      out[2] = 0;
      if (mc.f_49464910 != null) {
         for (List<C_47540058>[] layer : ((ParticleJob.Layers)mc.f_49464910).aetheris$fxLayers()) {
            out[2] += layer[0].size() + layer[1].size();
         }
      }
   }
}
