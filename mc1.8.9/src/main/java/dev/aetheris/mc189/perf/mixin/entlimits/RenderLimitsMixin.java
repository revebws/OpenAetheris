package dev.aetheris.mc189.perf.mixin.entlimits;

import dev.aetheris.mc189.perf.limits.EntityLimits;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_53593123.class})
public abstract class RenderLimitsMixin {
   @Inject(
      method = {"renderLivingLabel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$limitLabel(C_42232651 entity, String str, double x, double y, double z, int maxDistance, CallbackInfo ci) {
      if (EntityLimits.NAMETAG_SQ != Double.POSITIVE_INFINITY && entity.m_10588239(((C_53593123)(Object)this).m_92313062().f_95552023) > EntityLimits.NAMETAG_SQ) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderShadow"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$limitShadow(CallbackInfo ci) {
      if (EntityLimits.currentDistSq > EntityLimits.SHADOW_SQ) {
         ci.cancel();
      }
   }
}
