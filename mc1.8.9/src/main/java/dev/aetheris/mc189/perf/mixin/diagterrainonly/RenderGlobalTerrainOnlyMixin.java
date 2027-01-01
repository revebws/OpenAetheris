package dev.aetheris.mc189.perf.mixin.diagterrainonly;

import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalTerrainOnlyMixin {
   @Inject(
      method = {"renderSky(FI)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noSky(CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(
      method = {"renderClouds"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noClouds(CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noEntities(CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(
      method = {"drawBlockDamageTexture"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noDamage(CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(
      method = {"drawSelectionBox"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noOutline(CallbackInfo ci) {
      ci.cancel();
   }

   @Inject(
      method = {"renderWorldBorder"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noBorder(CallbackInfo ci) {
      ci.cancel();
   }
}
