package dev.aetheris.mc189.mixin;

import dev.aetheris.mc1710.like.RenderManagerLike;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_53593123.class})
public abstract class EntityShadowMixin {
   @Inject(
      method = {"renderShadow"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noShadow(CallbackInfo ci) {
      if (!RenderManagerLike.Shadows.on) {
         ci.cancel();
      }
   }
}
