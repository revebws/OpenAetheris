package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_35412243.class})
public abstract class ShadersOverlayMixin {
   @Shadow
   private C_88708284 f_85016326;

   @Inject(
      method = {"renderItemInFirstPerson"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$shadersHeldItem(float partialTicks, CallbackInfo ci) {
      if (Shaders.skipHeldItem(this.f_85016326)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderOverlays"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$shadersHandOverlays(float partialTicks, CallbackInfo ci) {
      if (Shaders.skipHandOverlays()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"renderWaterOverlayTexture"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$underwaterOverlay(float partialTicks, CallbackInfo ci) {
      if (!Shaders.underwaterOverlay()) {
         ci.cancel();
      }
   }
}
