package dev.aetheris.mc189.perf.mixin.diagglsync;

import dev.aetheris.mc189.diag.GlSyncCount;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {GL11.class},
   remap = false
)
public abstract class GL11SyncMixin {
   @Inject(
      method = {"glGetFloat(ILjava/nio/FloatBuffer;)V", "glGetInteger(ILjava/nio/IntBuffer;)V", "glGetBoolean(ILjava/nio/ByteBuffer;)V", "glGetDouble(ILjava/nio/DoubleBuffer;)V", "glFinish()V", "glFlush()V", "glReadPixels(IIIIIILjava/nio/ByteBuffer;)V", "glReadPixels(IIIIIILjava/nio/IntBuffer;)V", "glReadPixels(IIIIIILjava/nio/FloatBuffer;)V", "glReadPixels(IIIIIIJ)V", "glGetTexImage(IIIILjava/nio/ByteBuffer;)V", "glGetTexImage(IIIILjava/nio/IntBuffer;)V", "glGetTexImage(IIIIJ)V", "glGetTexLevelParameter(IIILjava/nio/IntBuffer;)V", "glGetTexParameter(IILjava/nio/IntBuffer;)V", "glGetLight(IILjava/nio/FloatBuffer;)V", "glGetMaterial(IILjava/nio/FloatBuffer;)V", "glGetTexEnv(IILjava/nio/IntBuffer;)V", "glGetTexGen(IILjava/nio/FloatBuffer;)V", "glGetClipPlane(ILjava/nio/DoubleBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncV(CallbackInfo ci) {
      GlSyncCount.hit(ci.getId());
   }

   @Inject(
      method = {"glGetFloat(I)F", "glGetInteger(I)I", "glGetBoolean(I)Z", "glGetDouble(I)D", "glGetError()I", "glIsEnabled(I)Z", "glGetString(I)Ljava/lang/String;", "glGetTexLevelParameteri(III)I", "glGetTexParameteri(II)I", "glGetTexEnvi(II)I", "glRenderMode(I)I", "glIsTexture(I)Z", "glGenTextures()I", "glGenLists(I)I"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$glsyncR(CallbackInfoReturnable<?> cir) {
      GlSyncCount.hit(cir.getId());
   }
}
