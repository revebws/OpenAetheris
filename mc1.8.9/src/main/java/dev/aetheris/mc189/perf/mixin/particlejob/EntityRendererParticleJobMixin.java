package dev.aetheris.mc189.perf.mixin.particlejob;

import dev.aetheris.mc189.perf.particle.ParticleJob;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererParticleJobMixin {
   @Inject(
      method = {"renderWorldPass"},
      at = {@At("RETURN")}
   )
   private void aetheris$settleParticles(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      ParticleJob.settle();
   }
}
