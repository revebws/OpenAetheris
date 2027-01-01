package dev.aetheris.mc189.perf.mixin.particlecollide;

import dev.aetheris.mc189.perf.particle.ParticleCollide;
import java.util.List;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class EffectRendererParticleCollideMixin {
   @Shadow
   protected C_64041439 f_79662056;
   @Shadow
   private List<C_47540058>[][] f_71918941;

   @Inject(
      method = {"updateEffects"},
      at = {@At("HEAD")}
   )
   private void aetheris$particlesTick(CallbackInfo ci) {
      ParticleCollide.begin(this.f_79662056);
   }

   @Inject(
      method = {"updateEffects"},
      at = {@At("RETURN")}
   )
   private void aetheris$particlesTicked(CallbackInfo ci) {
      ParticleCollide.end();
      if (ParticleCollide.timing()) {
         int n = 0;

         for (List<C_47540058>[] layer : this.f_71918941) {
            for (List<C_47540058> list : layer) {
               n += list.size();
            }
         }

         ParticleCollide.ticked(n);
      }
   }
}
