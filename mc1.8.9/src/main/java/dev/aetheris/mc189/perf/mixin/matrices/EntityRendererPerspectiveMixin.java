package dev.aetheris.mc189.perf.mixin.matrices;

import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import net.minecraft.unmapped.C_03140863;
import org.lwjgl.util.glu.Project;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_03140863.class})
public abstract class EntityRendererPerspectiveMixin {
   @Redirect(
      method = {"setupCameraTransform"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V"
      )}
   )
   private void aetheris$perspective(float fovy, float aspect, float zNear, float zFar) {
      Project.gluPerspective(fovy, aspect, zNear, zFar);
      if (MatrixMirror.recording) {
         MatrixMirror.perspective(fovy, aspect, zNear, zFar);
      }
   }
}
