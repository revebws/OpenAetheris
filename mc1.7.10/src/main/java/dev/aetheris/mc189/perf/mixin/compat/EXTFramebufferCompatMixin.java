package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatRecorder;
import org.lwjgl.opengl.EXTFramebufferObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {EXTFramebufferObject.class},
   remap = false
)
public abstract class EXTFramebufferCompatMixin {
   @Inject(
      method = {"glBindFramebufferEXT(II)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$barrier(int target, int fb, CallbackInfo ci) {
      CompatRecorder.barrier();
   }

   @Inject(
      method = {"glGenerateMipmapEXT(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$mipmap(int target, CallbackInfo ci) {
      CompatRecorder.textureChange();
   }
}
