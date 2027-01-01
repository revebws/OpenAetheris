package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatRecorder;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Minecraft.class})
public abstract class MinecraftCompatMixin {
   @Inject(
      method = {"runGameLoop"},
      at = {@At("HEAD")}
   )
   private void aetheris$compatFrame(CallbackInfo ci) {
      CompatRecorder.frameStart();
   }

   @Inject(
      method = {"getSystemTime"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$stoppedClock(CallbackInfoReturnable<Long> cir) {
      if (CompatRecorder.stoppedClock >= 0L) {
         cir.setReturnValue(CompatRecorder.stoppedClock);
      }
   }
}
