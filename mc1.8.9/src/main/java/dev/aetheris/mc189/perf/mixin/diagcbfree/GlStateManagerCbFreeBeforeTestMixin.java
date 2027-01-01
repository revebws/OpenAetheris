package dev.aetheris.mc189.perf.mixin.diagcbfree;

import dev.aetheris.mc189.diag.CbFreeOrder;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_37925375.class},
   priority = 500
)
public abstract class GlStateManagerCbFreeBeforeTestMixin {
   @Inject(
      method = {"depthMask"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$orderBeforeDepthMask(boolean mask, CallbackInfo ci) {
      if (CbFreeOrder.before(0, mask)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableRescaleNormal"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$orderBeforeRescale(CallbackInfo ci) {
      if (CbFreeOrder.before(1, true)) {
         ci.cancel();
      }
   }
}
