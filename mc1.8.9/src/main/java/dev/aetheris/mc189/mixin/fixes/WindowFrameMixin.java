package dev.aetheris.mc189.mixin.fixes;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"org.lwjgl.opengl.WindowsDisplay"},
   remap = false
)
public abstract class WindowFrameMixin {
   @Shadow
   private boolean resizable;

   @Inject(
      method = {"destroyWindow"},
      at = {@At("TAIL")}
   )
   private void aetheris$noFrame(CallbackInfo ci) {
      this.resizable = false;
   }
}
