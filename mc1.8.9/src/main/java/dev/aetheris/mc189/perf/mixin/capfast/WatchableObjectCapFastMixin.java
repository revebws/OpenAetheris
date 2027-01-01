package dev.aetheris.mc189.perf.mixin.capfast;

import dev.aetheris.mc189.arc.CaptureFast;
import net.minecraft.unmapped.C_61027059.C_95179189;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_95179189.class})
public abstract class WatchableObjectCapFastMixin {
   @Inject(
      method = {"setObject"},
      at = {@At("HEAD")}
   )
   private void aetheris$countWrite(Object value, CallbackInfo ci) {
      if (Thread.currentThread() == CaptureFast.clientThread) {
         CaptureFast.dataWrites++;
      }
   }
}
