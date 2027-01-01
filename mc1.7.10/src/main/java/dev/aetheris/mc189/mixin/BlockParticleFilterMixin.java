package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.video.ParticleFilter;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_81592558;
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
   private void aetheris$destroyShown(int x, int y, int z, C_81592558 block, int data, CallbackInfo ci) {
      if (!ParticleFilter.blocks()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"addBlockHitEffects"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$hitShown(int x, int y, int z, int side, CallbackInfo ci) {
      if (!ParticleFilter.blocks()) {
         ci.cancel();
      }
   }
}
