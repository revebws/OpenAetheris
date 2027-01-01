package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_53593123.class})
public abstract class ShadersShadowRenderMixin {
   @Inject(
      method = {"renderLivingLabel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$shadowLabel(C_42232651 entity, String text, double x, double y, double z, int maxDistance, CallbackInfo ci) {
      if (Shaders.shadowDrawing()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"doRenderShadowAndFire"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$shadowBlob(C_42232651 entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
      if (Shaders.shadowDrawing()) {
         ci.cancel();
      }
   }
}
