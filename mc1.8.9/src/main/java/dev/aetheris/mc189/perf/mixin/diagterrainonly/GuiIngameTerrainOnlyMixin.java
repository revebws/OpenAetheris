package dev.aetheris.mc189.perf.mixin.diagterrainonly;

import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class GuiIngameTerrainOnlyMixin {
   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noGui(CallbackInfo ci) {
      ci.cancel();
   }
}
