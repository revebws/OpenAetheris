package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.video.ParticleFilter;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class BlockParticleFilterMixin {
   @Inject(
      method = {"addBlockDestroyEffects"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$destroyShown(C_32594356 pos, C_15815210 state, CallbackInfo ci) {
      if (!ParticleFilter.blocks()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"addBlockHitEffects"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$hitShown(C_32594356 pos, C_28786548 side, CallbackInfo ci) {
      if (!ParticleFilter.blocks()) {
         ci.cancel();
      }
   }
}
