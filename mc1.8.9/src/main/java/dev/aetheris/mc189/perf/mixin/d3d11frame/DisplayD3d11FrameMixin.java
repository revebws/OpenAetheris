package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import org.lwjgl.opengl.Display;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Display.class},
   remap = false
)
public abstract class DisplayD3d11FrameMixin {
   @Inject(
      method = {"swapBuffers"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$d3d11FrameSwap(CallbackInfo ci) {
      if (ArcFrame.skipGlSwap()) {
         ci.cancel();
      }
   }
}
