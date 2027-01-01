package dev.aetheris.mc189.perf.mixin.entlimits;

import dev.aetheris.mc189.perf.limits.EntityLimits;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_84615110.class})
public abstract class RenderItemGlintMixin {
   @Inject(
      method = {"renderEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$limitGlint(CallbackInfo ci) {
      if (EntityLimits.currentDistSq > EntityLimits.GLINT_SQ) {
         ci.cancel();
      }
   }
}
