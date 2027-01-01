package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.settings.ClientLimits;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_32232284.class})
public abstract class RenderDistanceLimitsMixin {
   @Inject(
      method = {"shouldRender"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$distanceLimit(C_42232651 entity, C_93187338 camera, double camX, double camY, double camZ, CallbackInfoReturnable<Boolean> cir) {
      if (ClientLimits.tooFar(entity, camX, camY, camZ)) {
         cir.setReturnValue(false);
      }
   }
}
