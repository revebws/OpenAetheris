package dev.aetheris.mc189.perf.mixin.diagcbfree;

import dev.aetheris.mc189.diag.CbFreeOrder;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_37925375.class},
   priority = 1500
)
public abstract class GlStateManagerCbFreeAfterTestMixin {
   @Inject(
      method = {"depthMask"},
      at = {@At("HEAD")}
   )
   private static void aetheris$orderAfterDepthMask(boolean mask, CallbackInfo ci) {
      CbFreeOrder.after();
   }

   @Inject(
      method = {"disableRescaleNormal"},
      at = {@At("HEAD")}
   )
   private static void aetheris$orderAfterRescale(CallbackInfo ci) {
      CbFreeOrder.after();
   }
}
