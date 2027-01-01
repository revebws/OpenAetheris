package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatHooks;
import org.lwjgl.opengl.GL20;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {GL20.class},
   remap = false
)
public abstract class GL20CompatMixin {
   @Inject(
      method = {"glUseProgram(I)V"},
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
