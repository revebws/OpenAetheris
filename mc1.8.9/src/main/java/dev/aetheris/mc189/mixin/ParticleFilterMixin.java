package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.video.ParticleFilter;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_47540058;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_24384787.class})
public abstract class ParticleFilterMixin {
   @Inject(
      method = {"spawnEntityFX"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$particleShown(
      int particleID,
      boolean ignoreRange,
      double x,
      double y,
      double z,
      double xOffset,
      double yOffset,
      double zOffset,
      int[] parameters,
      CallbackInfoReturnable<C_47540058> cir
   ) {
      if (!ParticleFilter.shown(particleID)) {
         cir.setReturnValue(null);
      }
   }
}
