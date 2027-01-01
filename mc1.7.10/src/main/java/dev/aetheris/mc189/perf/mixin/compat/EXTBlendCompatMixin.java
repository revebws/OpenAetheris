package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatHooks;
import org.lwjgl.opengl.EXTBlendFuncSeparate;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {EXTBlendFuncSeparate.class},
   remap = false
)
public abstract class EXTBlendCompatMixin {
   @Inject(
      method = {"glBlendFuncSeparateEXT(IIII)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$blendFuncSeparate(int sr, int dr, int sa, int da, CallbackInfo ci) {
      CompatGl.blendFuncSeparate(sr, dr, sa, da);
      CompatHooks.off(ci);
   }
}
