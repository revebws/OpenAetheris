package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatHooks;
import org.lwjgl.opengl.ARBShaderObjects;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {ARBShaderObjects.class},
   remap = false
)
public abstract class ARBCompatMixin {
   @Inject(
      method = {"glUseProgramObjectARB(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$useProgram(int program, CallbackInfo ci) {
      CompatGl.useProgram(program);
      CompatHooks.off(ci);
   }
}
