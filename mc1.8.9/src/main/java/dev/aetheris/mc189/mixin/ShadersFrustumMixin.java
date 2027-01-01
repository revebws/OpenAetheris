package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_60973827;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_60973827.class})
public abstract class ShadersFrustumMixin {
   @Inject(
      method = {"isBoxInFrustum"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$shadersNoCulling(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, CallbackInfoReturnable<Boolean> cir) {
      if (Shaders.frustumOff()) {
         cir.setReturnValue(true);
      }
   }
}
