package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.render.PostEffects;
import dev.aetheris.mc189.render.WorldBlur;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class PostEffectsMixin {
   @Shadow
   private Minecraft f_61271335;

   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;renderWorld(FJ)V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$postEffects(float partialTicks, CallbackInfo ci) {
      PostEffects.afterWorld(this.f_61271335);
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At(
         value = "INVOKE_STRING",
         args = {"ldc=hand"},
         target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V"
      )}
   )
   private void aetheris$beforeHand(float partialTicks, long deadline, CallbackInfo ci) {
      WorldBlur.beforeHand(this.f_61271335, partialTicks);
   }

   @Inject(
      method = {"setupCameraTransform"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;orientCamera(F)V"
      )}
   )
   private void aetheris$beforeOrient(float partialTicks, int pass, CallbackInfo ci) {
      WorldBlur.beforeOrient();
   }
}
