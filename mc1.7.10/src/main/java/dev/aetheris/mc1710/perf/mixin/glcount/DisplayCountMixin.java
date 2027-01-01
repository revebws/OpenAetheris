package dev.aetheris.mc1710.perf.mixin.glcount;

import dev.aetheris.mc1710.perf.diag.GlCount;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Display.class},
   remap = false
)
public abstract class DisplayCountMixin {
   @Inject(
      method = {"update(Z)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$frame(boolean processMessages, CallbackInfo ci) {
      GlCount.frame();
   }
}
