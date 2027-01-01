package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatRecorder;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalCompatMixin {
   @Inject(
      method = {"renderSky(FI)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$skyEnter(float partialTicks, int pass, CallbackInfo ci) {
      CompatRecorder.push(4);
   }

   @Inject(
      method = {"renderSky(FI)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$skyLeave(float partialTicks, int pass, CallbackInfo ci) {
      CompatRecorder.pop();
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$entitiesEnter(CallbackInfo ci) {
      CompatRecorder.push(8);
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$entitiesLeave(CallbackInfo ci) {
      CompatRecorder.pop();
   }

   @Inject(
      method = {"drawSelectionBox", "drawBlockDamageTexture"},
      at = {@At("HEAD")}
   )
   private void aetheris$selectionEnter(CallbackInfo ci) {
      CompatRecorder.push(7);
   }

   @Inject(
      method = {"drawSelectionBox", "drawBlockDamageTexture"},
      at = {@At("RETURN")}
   )
   private void aetheris$selectionLeave(CallbackInfo ci) {
      CompatRecorder.pop();
   }
}
