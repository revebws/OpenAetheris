package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_16190149;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class EffectRendererCompatMixin {
   @Inject(
      method = {"renderParticles", "renderLitParticles"},
      at = {@At("HEAD")}
   )
   private void aetheris$particlesEnter(CallbackInfo ci) {
      CompatRecorder.push(5);
   }

   @Inject(
      method = {"renderParticles", "renderLitParticles"},
      at = {@At("RETURN")}
   )
   private void aetheris$particlesLeave(CallbackInfo ci) {
      CompatRecorder.pop();
   }

   @Inject(
      method = {"renderLitParticles"},
      at = {@At("HEAD")}
   )
   private void aetheris$litEnter(CallbackInfo ci) {
      Shaders.litParticles(true);
   }

   @Inject(
      method = {"renderLitParticles"},
      at = {@At("RETURN")}
   )
   private void aetheris$litLeave(CallbackInfo ci) {
      Shaders.litParticles(false);
   }
}
