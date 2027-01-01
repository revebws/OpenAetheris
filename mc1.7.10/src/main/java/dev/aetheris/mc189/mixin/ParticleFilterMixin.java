package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.video.ParticleFilter;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.util.EnumParticleTypes;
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
      String word, double x, double y, double z, double xOffset, double yOffset, double zOffset, CallbackInfoReturnable<C_47540058> cir
   ) {
      EnumParticleTypes kind = EnumParticleTypes.of(word);
      if (kind != null && !ParticleFilter.shown(kind.getParticleID())) {
         cir.setReturnValue(null);
      }
   }
}
