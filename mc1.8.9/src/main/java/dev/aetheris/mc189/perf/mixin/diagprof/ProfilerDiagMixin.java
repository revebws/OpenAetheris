package dev.aetheris.mc189.perf.mixin.diagprof;

import dev.aetheris.mc189.diag.FrameProf;
import net.minecraft.unmapped.C_27154081;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_27154081.class})
public abstract class ProfilerDiagMixin {
   @Inject(
      method = {"startSection"},
      at = {@At("HEAD")}
   )
   private void aetheris$diagStart(String name, CallbackInfo ci) {
      FrameProf.vanillaStart(this, name);
   }

   @Inject(
      method = {"endSection"},
      at = {@At("HEAD")}
   )
   private void aetheris$diagEnd(CallbackInfo ci) {
      FrameProf.vanillaEnd(this);
   }
}
