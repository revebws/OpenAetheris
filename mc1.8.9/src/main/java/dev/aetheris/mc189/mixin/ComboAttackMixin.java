package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.HitSignal;
import dev.aetheris.mc189.modules.PvpModules;
import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34267874;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_34267874.class})
public abstract class ComboAttackMixin {
   @Shadow
   public abstract boolean m_52384723();

   @Inject(
      method = {"attackEntity"},
      at = {@At("HEAD")}
   )
   private void aetheris$comboAttack(C_40996800 player, C_42232651 target, CallbackInfo ci) {
      if (!this.m_52384723()) {
         HitSignal.attacked(target);
         if (target != null) {
            Recorder.attacked(target, PvpModules.distanceTo(target));
         }

         Features.HIT_PARTICLES.attacked(Minecraft.m_20213497(), target);
      }
   }
}
