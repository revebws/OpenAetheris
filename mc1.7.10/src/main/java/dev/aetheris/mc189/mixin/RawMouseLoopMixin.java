package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.input.RawMouse;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class RawMouseLoopMixin {
   @Inject(
      method = {"startGame"},
      at = {@At("TAIL")}
   )
   private void aetheris$rawStart(CallbackInfo ci) {
      RawMouse.start((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At("HEAD")}
   )
   private void aetheris$rawLoop(CallbackInfo ci) {
      RawMouse.loop((Minecraft)(Object)this);
   }
}
