package dev.aetheris.mc189.perf.mixin.diagterrainonly;

import net.minecraft.unmapped.C_16190149;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class EffectRendererTerrainOnlyMixin {
   @Inject(
      method = {"renderParticles"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noParticles(CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(
      method = {"renderLitParticles"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noLitParticles(CallbackInfo ci) {
      ci.cancel();
   }
}
