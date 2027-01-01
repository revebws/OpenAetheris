package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.GLContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {GLContext.class},
   remap = false
)
public abstract class GLContextD3d11FrameMixin {
   @Inject(
      method = {"getCapabilities"},
      at = {@At("HEAD")},
      remap = false
   )
   private static void aetheris$d3d11FrameGlCall(CallbackInfoReturnable<ContextCapabilities> cir) {
      ArcFrame.glCall();
   }
}
