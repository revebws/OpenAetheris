package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.video.Antialiasing;
import net.minecraft.unmapped.C_06196994;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_06196994.class})
public abstract class AntialiasingFramebufferMixin {
   @Inject(
      method = {"bindFramebuffer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$multisampled(boolean viewport, CallbackInfo ci) {
      if (Antialiasing.bindInstead((C_06196994)(Object)this, viewport)) {
         ci.cancel();
      }
   }
}
