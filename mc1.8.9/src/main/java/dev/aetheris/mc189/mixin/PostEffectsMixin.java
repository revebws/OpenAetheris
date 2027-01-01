package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.render.PostEffects;
import dev.aetheris.mc189.render.WorldBlur;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class PostEffectsMixin {
   @Shadow
   @Final
   private Minecraft f_61271335;

   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;renderWorld(FJ)V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$postEffects(float partialTicks, long nanoTime, CallbackInfo ci) {
      PostEffects.afterWorld(this.f_61271335);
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
