package dev.aetheris.mc189.perf.mixin.lazyfrustum;

import dev.aetheris.mc189.perf.chunk.LazyFrustum;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_61390454;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalLazyFrustumMixin {
   @Shadow
   private C_61390454 f_46495713;

   @Inject(
      method = {"setWorldAndLoadRenderers"},
      at = {@At("HEAD")}
   )
   private void aetheris$worldChanged(C_34399650 world, CallbackInfo ci) {
      LazyFrustum.clear();
   }

   @Redirect(
      method = {"setWorldAndLoadRenderers"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;loadRenderers()V"
      )}
   )
   private void aetheris$deferGrid(C_24384787 self) {
      if (this.f_46495713 == null) {
         self.m_12518137();
      } else {
         LazyFrustum.defer(self);
      }
   }

   @Inject(
      method = {"loadRenderers"},
      at = {@At("HEAD")}
   )
   private void aetheris$built(CallbackInfo ci) {
      LazyFrustum.clear();
   }
}
