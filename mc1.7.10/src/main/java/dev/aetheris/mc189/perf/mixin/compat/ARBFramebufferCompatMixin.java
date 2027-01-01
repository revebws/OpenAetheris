package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatRecorder;
import org.lwjgl.opengl.ARBFramebufferObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {ARBFramebufferObject.class},
   remap = false
)
public abstract class ARBFramebufferCompatMixin {
   @Inject(
      method = {"glBindFramebuffer(II)V", "glBlitFramebuffer(IIIIIIIIII)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$barrier(CallbackInfo ci) {
      CompatRecorder.barrier();
   }

   @Inject(
      method = {"glGenerateMipmap(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$mipmap(int target, CallbackInfo ci) {
      CompatRecorder.textureChange();
   }
}
