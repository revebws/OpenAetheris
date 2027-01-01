package dev.aetheris.mc189.perf.mixin.matrices;

import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_59676445;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_59676445.class})
public abstract class ClippingHelperImplMixin {
   @Redirect(
      method = {"init"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;getFloat(ILjava/nio/FloatBuffer;)V"
      )}
   )
   private void aetheris$readMatrix(int pname, FloatBuffer params) {
      if (!MatrixMirror.fill(pname, params)) {
         C_37925375.m_29750671(pname, params);
      }
   }
}
