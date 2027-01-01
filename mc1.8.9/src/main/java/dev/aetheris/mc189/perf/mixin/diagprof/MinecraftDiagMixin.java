package dev.aetheris.mc189.perf.mixin.diagprof;

import dev.aetheris.mc189.diag.FrameProf;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftDiagMixin {
   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;updateDisplay()V"
      )}
   )
   private void aetheris$diagDisplayStart(CallbackInfo ci) {
      FrameProf.start("updateDisplay");
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;updateDisplay()V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$diagDisplayEnd(CallbackInfo ci) {
      FrameProf.end();
   }
}
