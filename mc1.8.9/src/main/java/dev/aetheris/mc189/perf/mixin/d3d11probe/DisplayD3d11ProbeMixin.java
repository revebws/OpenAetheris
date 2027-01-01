package dev.aetheris.mc189.perf.mixin.d3d11probe;

import dev.aetheris.mc189.arc.D3d11Probe;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Display.class},
   remap = false
)
public abstract class DisplayD3d11ProbeMixin {
   @Inject(
      method = {"swapBuffers"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$probeSwap(CallbackInfo ci) {
      if (D3d11Probe.skipGlSwap()) {
         ci.cancel();
      }
   }
}
