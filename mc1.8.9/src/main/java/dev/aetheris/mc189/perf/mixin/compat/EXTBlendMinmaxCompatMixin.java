package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatHooks;
import org.lwjgl.opengl.EXTBlendMinmax;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {EXTBlendMinmax.class},
   remap = false
)
public abstract class EXTBlendMinmaxCompatMixin {
   @Inject(
      method = {"glBlendEquationEXT(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$blendEquation(int mode, CallbackInfo ci) {
      CompatGl.blendEquation(mode);
      CompatHooks.off(ci);
   }
}
