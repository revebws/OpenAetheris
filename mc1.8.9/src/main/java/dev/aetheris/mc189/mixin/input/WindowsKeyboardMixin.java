package dev.aetheris.mc189.mixin.input;

import dev.aetheris.mc189.input.WaitingInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   targets = {"org.lwjgl.opengl.WindowsKeyboard"},
   remap = false
)
public abstract class WindowsKeyboardMixin {
   @Inject(
      method = {"handleKey"},
      at = {@At("TAIL")}
   )
   private void aetheris$keyArrived(CallbackInfo ci) {
      WaitingInput.keyArrived();
   }
}
