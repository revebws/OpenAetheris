package dev.aetheris.mc189.perf.mixin.diaggpu;

import dev.aetheris.mc189.diag.GpuProf;
import net.minecraft.unmapped.C_27154081;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_27154081.class})
public abstract class ProfilerGpuMixin {
   @Inject(
      method = {"startSection"},
      at = {@At("HEAD")}
   )
   private void aetheris$gpuStart(String name, CallbackInfo ci) {
      GpuProf.vanillaStart(this, name);
   }

   @Inject(
      method = {"endSection"},
      at = {@At("HEAD")}
   )
   private void aetheris$gpuEnd(CallbackInfo ci) {
      GpuProf.vanillaEnd(this);
   }
}
