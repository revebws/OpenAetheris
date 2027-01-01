package dev.aetheris.mc189.perf.mixin.diagparticle;

import dev.aetheris.mc189.diag.ParticleTime;
import java.util.List;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_47540058;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_16190149.class},
   priority = 2000
)
public abstract class EffectRendererParticleTimeMixin {
   @Shadow
   private List<C_47540058>[][] f_71918941;

   @Inject(
      method = {"renderParticles"},
      at = {@At("HEAD")}
   )
   private void aetheris$touchParticles(CallbackInfo ci) {
      ParticleTime.touch(this.f_71918941);
   }

   @Inject(
      method = {"renderParticles", "renderLitParticles"},
      at = {@At("HEAD")}
   )
   private void aetheris$timeRender(CallbackInfo ci) {
      ParticleTime.renderStart();
   }

   @Inject(
      method = {"renderParticles", "renderLitParticles"},
      at = {@At("RETURN")}
   )
   private void aetheris$timeRendered(CallbackInfo ci) {
      ParticleTime.renderEnd();
   }

   @Inject(
      method = {"updateEffects"},
      at = {@At("HEAD")}
   )
   private void aetheris$timeTick(CallbackInfo ci) {
      ParticleTime.tickStart();
   }

   @Inject(
      method = {"updateEffects"},
      at = {@At("RETURN")}
   )
   private void aetheris$timeTicked(CallbackInfo ci) {
      int n = 0;

      for (List<C_47540058>[] layer : this.f_71918941) {
         for (List<C_47540058> list : layer) {
            n += list.size();
         }
      }

      ParticleTime.tickEnd(n);
   }
}
