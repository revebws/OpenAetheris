package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.settings.ClientLimits;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_32232284.class})
public abstract class RenderDistanceLimitsMixin {
   @Shadow
   public double f_38088493;
   @Shadow
   public double f_85335818;
   @Shadow
   public double f_51446732;

   @Inject(
      method = {"renderEntitySimple"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$distanceLimit(C_42232651 entity, float partialTicks, CallbackInfoReturnable<Boolean> cir) {
      if (ClientLimits.tooFar(entity, this.f_38088493, this.f_85335818, this.f_51446732)) {
         cir.setReturnValue(false);
      }
   }
}
