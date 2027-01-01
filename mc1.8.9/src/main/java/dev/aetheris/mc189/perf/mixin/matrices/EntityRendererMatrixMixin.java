package dev.aetheris.mc189.perf.mixin.matrices;

import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererMatrixMixin {
   @Inject(
      method = {"setupCameraTransform"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginRecording(float partialTicks, int pass, CallbackInfo ci) {
      MatrixMirror.begin();
   }

   @Inject(
      method = {"setupCameraTransform"},
      at = {@At("RETURN")}
   )
   private void aetheris$endRecording(float partialTicks, int pass, CallbackInfo ci) {
      if (MatrixMirror.recording) {
         MatrixMirror.end();
      }
   }
}
