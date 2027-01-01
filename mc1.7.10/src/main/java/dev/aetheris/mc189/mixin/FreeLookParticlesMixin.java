package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class FreeLookParticlesMixin {
   @Inject(
      method = {"renderLitParticles"},
      at = {@At("HEAD")}
   )
   private void aetheris$freeLookLit(C_42232651 view, float partialTicks, CallbackInfo ci) {
      Features.FREE_LOOK.begin();
   }

   @Inject(
      method = {"renderLitParticles"},
      at = {@At("RETURN")}
   )
   private void aetheris$freeLookLitEnd(C_42232651 view, float partialTicks, CallbackInfo ci) {
      Features.FREE_LOOK.end();
   }
}
