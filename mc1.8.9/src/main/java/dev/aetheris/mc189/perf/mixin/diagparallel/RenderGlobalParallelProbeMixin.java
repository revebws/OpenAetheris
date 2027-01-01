package dev.aetheris.mc189.perf.mixin.diagparallel;

import dev.aetheris.mc189.diag.ParallelProbe;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_24384787.class},
   priority = 900
)
public abstract class RenderGlobalParallelProbeMixin {
   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$probeLoopStart(CallbackInfo ci) {
      ParallelProbe.loopStart();
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$probeLoopEnd(CallbackInfo ci) {
      ParallelProbe.loopEnd();
   }
}
