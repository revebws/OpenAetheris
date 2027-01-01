package dev.aetheris.mc189.perf.mixin.particleair;

import dev.aetheris.mc189.perf.particle.ParticleAir;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class EffectRendererParticleAirMixin {
   @Shadow
   protected C_64041439 f_79662056;

   @Inject(
      method = {"updateEffects"},
      at = {@At("HEAD")}
   )
   private void aetheris$airTick(CallbackInfo ci) {
      ParticleAir.begin(this.f_79662056);
   }

   @Inject(
      method = {"updateEffects"},
      at = {@At("RETURN")}
   )
   private void aetheris$airTicked(CallbackInfo ci) {
      ParticleAir.end();
   }
}
