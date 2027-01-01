package dev.aetheris.mc189.perf.mixin.lazyfrustum;

import dev.aetheris.mc189.perf.chunk.LazyFrustum;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererLazyFrustumMixin {
   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At("HEAD")}
   )
   private void aetheris$gridBeforeFrame(CallbackInfo ci) {
      LazyFrustum.flush();
   }
}
