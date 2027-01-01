package dev.aetheris.mc189.mixin.pvp;

import dev.aetheris.mc189.hud.HudIcons;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_84615110.class})
public abstract class HudGlintMixin {
   @Inject(
      method = {"renderEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$hudGlint(CallbackInfo ci) {
      if (HudIcons.hideGlint()) {
         ci.cancel();
      }
   }
}
