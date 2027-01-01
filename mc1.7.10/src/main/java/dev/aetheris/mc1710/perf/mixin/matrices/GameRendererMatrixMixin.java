package dev.aetheris.mc1710.perf.mixin.matrices;

import dev.aetheris.mc1710.perf.matrix.MatrixMirror;
import net.minecraft.unmapped.C_03140863;
import org.lwjgl.util.glu.Project;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class GameRendererMatrixMixin {
   @Inject(
      method = {"setupCameraTransform"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginRecording(float tickDelta, int eye, CallbackInfo ci) {
      MatrixMirror.begin();
   }

   @Inject(
      method = {"setupCameraTransform"},
      at = {@At("RETURN")}
   )
   private void aetheris$endRecording(float tickDelta, int eye, CallbackInfo ci) {
      MatrixMirror.end();
   }

   @Redirect(
      method = {"setupCameraTransform"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V",
         remap = false
      )}
   )
   private void aetheris$perspective(float fovy, float aspect, float zNear, float zFar) {
      MatrixMirror.inPerspective = true;

      try {
         Project.gluPerspective(fovy, aspect, zNear, zFar);
      } finally {
         MatrixMirror.inPerspective = false;
      }

      if (MatrixMirror.recording) {
         MatrixMirror.perspective(fovy, aspect, zNear, zFar);
      }
   }
}
