package dev.aetheris.mc1710.perf.mixin.matrices;

import dev.aetheris.mc1710.perf.matrix.MatrixMirror;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_93577926;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_93577926.class})
public abstract class CameraMatrixMixin {
   @Redirect(
      method = {"updateRenderInfo"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Lorg/lwjgl/opengl/GL11;glGetFloat(ILjava/nio/FloatBuffer;)V"
      )}
   )
   private static void aetheris$readMatrix(int pname, FloatBuffer params) {
      MatrixMirror.getFloat(pname, params);
   }

   @Redirect(
      method = {"updateRenderInfo"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Lorg/lwjgl/opengl/GL11;glGetInteger(ILjava/nio/IntBuffer;)V"
      )}
   )
   private static void aetheris$readViewport(int pname, IntBuffer params) {
      MatrixMirror.getInteger(pname, params);
   }
}
