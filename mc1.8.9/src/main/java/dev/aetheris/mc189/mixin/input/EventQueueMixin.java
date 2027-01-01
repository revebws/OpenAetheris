package dev.aetheris.mc189.mixin.input;

import dev.aetheris.mc189.input.WaitingInput;
import java.nio.ByteBuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   targets = {"org.lwjgl.opengl.EventQueue"},
   remap = false
)
public abstract class EventQueueMixin {
   @Inject(
      method = {"putEvent"},
      at = {@At("HEAD")}
   )
   private void aetheris$number(ByteBuffer event, CallbackInfoReturnable<Boolean> cir) {
      WaitingInput.number(event);
   }
}
