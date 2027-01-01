package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.perf.Opt;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_02041937;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_68333747.class})
public abstract class RenderChunkMatrixBufferMixin {
   @Unique
   private static final boolean aetheris$noBuffer = Opt.enabled("lazymatrix");

   @Redirect(
      method = {"<init>"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GLAllocation;createDirectFloatBuffer(I)Ljava/nio/FloatBuffer;"
      )}
   )
   private FloatBuffer aetheris$matrixBuffer(int size) {
      return aetheris$noBuffer && ArcFrame.full() ? null : C_02041937.m_39839129(size);
   }
}
