package dev.aetheris.mc189.mixin;

import dev.aetheris.core.AetherisCore;
import dev.aetheris.core.VideoSettings;
import dev.aetheris.mc189.features.FovEffects;
import net.minecraft.unmapped.C_57778754;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_57778754.class})
public abstract class AbstractClientPlayerMixin {
   @Inject(
      method = {"getAdjustedMovementSpeed"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noDynamicFov(CallbackInfoReturnable<Float> cir) {
      AetherisCore core = AetherisCore.get();
      if (core != null && !core.modules.video.dynamicFov.get()) {
         cir.setReturnValue(1.0F);
      }
   }

   @Inject(
      method = {"getAdjustedMovementSpeed"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void aetheris$fovByEffect(CallbackInfoReturnable<Float> cir) {
      AetherisCore core = AetherisCore.get();
      if (core != null) {
         VideoSettings video = core.modules.video;
         if (video.dynamicFov.get() && FovEffects.changed(video)) {
            cir.setReturnValue(FovEffects.modifier((C_57778754)(Object)this, video));
         }
      }
   }
}
