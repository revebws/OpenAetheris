package dev.aetheris.mc1710.perf.mixin.matrices;

import dev.aetheris.mc1710.perf.matrix.MatrixMirror;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_59676445;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_59676445.class})
public abstract class FrustumMatrixMixin {
   @Redirect(
      method = {"init"},
      at = {@At(
         value = "INVOKE",
         remap = false,
         target = "Lorg/lwjgl/opengl/GL11;glGetFloat(ILjava/nio/FloatBuffer;)V"
      )}
   )
   private void aetheris$readMatrix(int pname, FloatBuffer params) {
      MatrixMirror.getFloat(pname, params);
   }
}
