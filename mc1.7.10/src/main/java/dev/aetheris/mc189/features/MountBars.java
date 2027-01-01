package dev.aetheris.mc189.features;

import dev.aetheris.module.StatusBarsModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;

public final class MountBars {
   private MountBars() {
   }

   public static C_42232651 mount(Minecraft mc) {
      C_42232651 seen = mc.getRenderViewEntity();
      return Features.STATUS_BARS.keepsHunger() && seen != null && seen == mc.f_28396371 ? seen.f_03824457 : null;
   }

   public static int textsUp(Minecraft mc) {
      return !(mount(mc) instanceof C_74425583 animal && (mc.f_17639899 == null || mc.f_17639899.m_20190380()))
         ? 0
         : StatusBarsModule.textsUp(animal.m_42484344());
   }
}
