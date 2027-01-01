package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatHooks;
import org.lwjgl.opengl.ARBBufferObject;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {ARBBufferObject.class},
   remap = false
)
public abstract class ARBBufferCompatMixin {
   @Inject(
      method = {"glBindBufferARB(II)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$bindBuffer(int target, int buffer, CallbackInfo ci) {
      CompatGl.bindBuffer(target, buffer);
      CompatHooks.off(ci);
   }
}
