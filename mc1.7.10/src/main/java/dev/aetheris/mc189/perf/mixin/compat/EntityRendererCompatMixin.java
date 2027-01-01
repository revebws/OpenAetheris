package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatRecorder;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererCompatMixin {
   @Inject(
      method = {"renderHand"},
      at = {@At("HEAD")}
   )
   private void aetheris$handEnter(CallbackInfo ci) {
      CompatRecorder.push(3);
   }

   @Inject(
      method = {"renderHand"},
      at = {@At("RETURN")}
   )
   private void aetheris$handLeave(CallbackInfo ci) {
      CompatRecorder.pop();
   }

   @Inject(
      method = {"renderRainSnow"},
      at = {@At("HEAD")}
   )
   private void aetheris$weatherEnter(CallbackInfo ci) {
      CompatRecorder.push(6);
   }

   @Inject(
      method = {"renderRainSnow"},
      at = {@At("RETURN")}
   )
   private void aetheris$weatherLeave(CallbackInfo ci) {
      CompatRecorder.pop();
   }

   @Inject(
      method = {"renderCloudsCheck"},
      at = {@At("HEAD")}
   )
   private void aetheris$cloudsEnter(CallbackInfo ci) {
      CompatRecorder.push(9);
   }

   @Inject(
      method = {"renderCloudsCheck"},
      at = {@At("RETURN")}
   )
   private void aetheris$cloudsLeave(CallbackInfo ci) {
      CompatRecorder.pop();
   }

   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiScreen;drawScreen(IIF)V"
      )}
   )
   private void aetheris$screenEnter(CallbackInfo ci) {
      CompatRecorder.push(2);
   }

   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiScreen;drawScreen(IIF)V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$screenLeave(CallbackInfo ci) {
      CompatRecorder.pop();
   }
}
