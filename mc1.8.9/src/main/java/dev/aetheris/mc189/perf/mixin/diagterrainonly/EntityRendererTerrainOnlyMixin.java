package dev.aetheris.mc189.perf.mixin.diagterrainonly;

import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererTerrainOnlyMixin {
   @Inject(
      method = {"renderRainSnow"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noWeather(CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(
      method = {"renderHand"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noHand(CallbackInfo ci) {
      ci.cancel();
   }

   @Redirect(
      method = {"updateTorchFlicker"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/Math;random()D",
         remap = false
      )}
   )
   private double aetheris$restingFlicker() {
      return 0.5;
   }
}
