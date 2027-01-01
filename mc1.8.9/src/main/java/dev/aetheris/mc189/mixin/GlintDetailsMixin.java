package dev.aetheris.mc189.mixin;

import dev.aetheris.core.AetherisCore;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_84615110.class})
public abstract class GlintDetailsMixin {
   @Inject(
      method = {"renderEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$glint(CallbackInfo ci) {
      AetherisCore core = AetherisCore.get();
      if (core != null && !core.modules.video.glint.get()) {
         ci.cancel();
      }
   }
}
