package dev.aetheris.mc189.perf.mixin.diagglsync;

import dev.aetheris.mc189.diag.GlSyncCount;
import org.lwjgl.opengl.GL30;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {GL30.class},
   remap = false
)
public abstract class GL30SyncMixin {
   @Inject(
      method = {"glGetInteger(IILjava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncV(CallbackInfo ci) {
      GlSyncCount.hit(ci.getId());
   }

   @Inject(
      method = {"glMapBufferRange(IJJILjava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;", "glCheckFramebufferStatus(I)I", "glGenFramebuffers()I", "glGenVertexArrays()I", "glGetInteger(II)I", "glGetFramebufferAttachmentParameteri(III)I"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncR(CallbackInfoReturnable<?> cir) {
      GlSyncCount.hit(cir.getId());
   }
}
