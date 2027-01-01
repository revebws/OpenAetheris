package dev.aetheris.mc189.perf.mixin.guibatch;

import dev.aetheris.mc189.perf.gui.GuiBatch;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class GuiIngameBatchMixin {
   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("HEAD")}
   )
   private void aetheris$overlayStart(float partialTicks, CallbackInfo ci) {
      GuiBatch.overlayStart();
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("RETURN")}
   )
   private void aetheris$overlayEnd(float partialTicks, CallbackInfo ci) {
      GuiBatch.overlayEnd();
   }

   @Inject(
      method = {"renderPlayerStats"},
      at = {@At("HEAD")}
   )
   private void aetheris$statsBegin(C_43718703 sr, CallbackInfo ci) {
      GuiBatch.begin();
   }

   @Inject(
      method = {"renderPlayerStats"},
      at = {@At("RETURN")}
   )
   private void aetheris$statsEnd(C_43718703 sr, CallbackInfo ci) {
      GuiBatch.end();
   }

   @Inject(
      method = {"renderExpBar"},
      at = {@At("HEAD")}
   )
   private void aetheris$expBegin(C_43718703 sr, int x, CallbackInfo ci) {
      GuiBatch.begin();
   }

   @Inject(
      method = {"renderExpBar"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/profiler/Profiler;endSection()V",
         ordinal = 0
      ), @At("RETURN")}
   )
   private void aetheris$expEnd(C_43718703 sr, int x, CallbackInfo ci) {
      GuiBatch.end();
   }

   @Inject(
      method = {"renderHorseJumpBar"},
      at = {@At("HEAD")}
   )
   private void aetheris$jumpBegin(C_43718703 sr, int x, CallbackInfo ci) {
      GuiBatch.begin();
   }

   @Inject(
      method = {"renderHorseJumpBar"},
      at = {@At("RETURN")}
   )
   private void aetheris$jumpEnd(C_43718703 sr, int x, CallbackInfo ci) {
      GuiBatch.end();
   }

   @Inject(
      method = {"renderTooltip"},
      at = {@At("HEAD")}
   )
   private void aetheris$hotbarBegin(C_43718703 sr, float partialTicks, CallbackInfo ci) {
      GuiBatch.begin();
   }

   @Inject(
      method = {"renderTooltip"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;enableRescaleNormal()V",
         ordinal = 0
      ), @At("RETURN")}
   )
   private void aetheris$hotbarEnd(C_43718703 sr, float partialTicks, CallbackInfo ci) {
      GuiBatch.end();
   }
}
