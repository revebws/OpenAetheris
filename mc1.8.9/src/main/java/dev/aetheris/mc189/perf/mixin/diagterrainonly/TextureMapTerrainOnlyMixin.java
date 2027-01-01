package dev.aetheris.mc189.perf.mixin.diagterrainonly;

import net.minecraft.unmapped.C_83717615;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_83717615.class})
public abstract class TextureMapTerrainOnlyMixin {
   @Inject(
      method = {"updateAnimations"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$frozen(CallbackInfo ci) {
      ci.cancel();
   }
}
