package dev.aetheris.mc189.features;

import dev.aetheris.mc189.game.Game;
import dev.aetheris.module.ParticlesModule;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_74425583;

public final class HitParticles extends ParticlesModule {
   public int extra(C_53395757 type) {
      if (!this.isEnabled()) {
         return 0;
      } else {
         return type == C_53395757.f_80134774 ? this.critical.getInt() - 1 : (type == C_53395757.f_15037322 ? this.enchanted.getInt() - 1 : 0);
      }
   }

   public void attacked(Minecraft mc, C_42232651 target) {
      if (this.isEnabled()
         && this.always.get()
         && target instanceof C_74425583 living
         && target.m_48190713()
         && C_47465897.m_85323163(mc.f_28396371.m_68650840(), living.m_21719049()) <= 0.0F) {
         Game.emit(mc, target, C_53395757.f_15037322);
      }
   }

   public static boolean shown(C_42232651 thrower, ParticlesModule.Own what) {
      HitParticles module = Features.HIT_PARTICLES;
      if (!module.hidesOwn()) {
         return true;
      } else {
         Minecraft mc = Minecraft.m_20213497();
         return !module.hides(thrower, mc.f_28396371, what, mc.f_58088711.f_33865429 == 0 && mc.m_67314413() == mc.f_28396371);
      }
   }
}
