package dev.aetheris.mc189.perf.mixin.diagslow;

import dev.aetheris.mc189.diag.SlowFrames;
import net.minecraft.unmapped.C_27154081;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_27154081.class})
public abstract class ProfilerSlowFramesMixin {
   @Inject(
      method = {"startSection"},
      at = {@At("HEAD")}
   )
   private void aetheris$slowFramesSection(String name, CallbackInfo ci) {
      SlowFrames.section(this, name);
   }
}
