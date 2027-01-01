package dev.aetheris.mc189.perf.mixin.diagglsync;

import dev.aetheris.mc189.diag.GlSyncCount;
import org.lwjgl.opengl.GL32;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {GL32.class},
   remap = false
)
public abstract class GL32SyncMixin {
   @Inject(
      method = {"glDeleteSync(Lorg/lwjgl/opengl/GLSync;)V", "glGetInteger64(ILjava/nio/LongBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncV(CallbackInfo ci) {
      GlSyncCount.hit(ci.getId());
   }

   @Inject(
      method = {"glFenceSync(II)Lorg/lwjgl/opengl/GLSync;", "glClientWaitSync(Lorg/lwjgl/opengl/GLSync;IJ)I", "glGetSynci(Lorg/lwjgl/opengl/GLSync;I)I", "glGetInteger64(I)J"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncR(CallbackInfoReturnable<?> cir) {
      GlSyncCount.hit(cir.getId());
   }
}
