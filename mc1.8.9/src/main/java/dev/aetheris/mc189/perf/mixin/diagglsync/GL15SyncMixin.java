package dev.aetheris.mc189.perf.mixin.diagglsync;

import dev.aetheris.mc189.diag.GlSyncCount;
import org.lwjgl.opengl.GL15;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {GL15.class},
   remap = false
)
public abstract class GL15SyncMixin {
   @Inject(
      method = {"glGetQueryObject(IILjava/nio/IntBuffer;)V", "glGetQueryObjectu(IILjava/nio/IntBuffer;)V", "glGetBufferParameter(IILjava/nio/IntBuffer;)V", "glGetBufferSubData(IJLjava/nio/ByteBuffer;)V", "glGetQuery(IILjava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncV(CallbackInfo ci) {
      GlSyncCount.hit(ci.getId());
   }

   @Inject(
      method = {"glGetQueryObjecti(II)I", "glGetQueryObjectui(II)I", "glMapBuffer(IILjava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;", "glMapBuffer(IIJLjava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;", "glUnmapBuffer(I)Z", "glGetBufferParameteri(II)I", "glIsBuffer(I)Z", "glGenBuffers()I", "glGenQueries()I", "glGetQueryi(II)I"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncR(CallbackInfoReturnable<?> cir) {
      GlSyncCount.hit(cir.getId());
   }
}
