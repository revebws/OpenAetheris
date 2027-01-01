package dev.aetheris.mc189.perf.mixin.entlimits;

import dev.aetheris.mc189.perf.limits.EntityLimits;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_32232284.class})
public abstract class RenderManagerLimitsMixin {
   @Inject(
      method = {"doRenderEntity"},
      at = {@At("HEAD")}
   )
   private void aetheris$markDistance(
      C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir
   ) {
      if (EntityLimits.ANY) {
         EntityLimits.currentDistSq = ((C_32232284)(Object)this).m_82523525(entity.f_78826675, entity.f_31030949, entity.f_97691941);
      }
   }

   @Inject(
      method = {"doRenderEntity"},
      at = {@At("RETURN")}
   )
   private void aetheris$clearDistance(
      C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir
   ) {
      if (EntityLimits.ANY) {
         EntityLimits.currentDistSq = 0.0;
      }
   }
}
