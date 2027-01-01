package dev.aetheris.mc189.mixin;

import dev.aetheris.core.AetherisCore;
import net.minecraft.unmapped.C_90532916;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_90532916.class})
public abstract class CloudHeightMixin {
   @Inject(
      method = {"getCloudHeight"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void aetheris$cloudHeight(CallbackInfoReturnable<Float> cir) {
      AetherisCore core = AetherisCore.get();
      if (core != null && core.modules.video.cloudHeight.getInt() != 128) {
         cir.setReturnValue((float)core.modules.video.cloudHeight.getInt());
      }
   }
}
