package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_32232284.class})
public abstract class HitboxesMixin {
   @Inject(
      method = {"renderDebugBoundingBox"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$hitbox(C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
      if (Features.HITBOXES.draw(entity, x, y, z, partialTicks)) {
         ci.cancel();
      }
   }
}
