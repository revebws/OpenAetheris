package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_57778754;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class FreeLookCameraMixin {
   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At("HEAD")}
   )
   private void aetheris$freeLookFrame(float partialTicks, long nanoTime, CallbackInfo ci) {
      Features.FREE_LOOK.frame(Minecraft.m_20213497());
   }

   @WrapWithCondition(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityPlayerSP;setAngles(FF)V"
      )}
   )
   private boolean aetheris$freeLookTurn(C_57778754 player, float yaw, float pitch) {
      return !Features.FREE_LOOK.turn(yaw, pitch);
   }

   @Inject(
      method = {"orientCamera"},
      at = {@At("HEAD")}
   )
   private void aetheris$freeLookCamera(float partialTicks, CallbackInfo ci) {
      Features.FREE_LOOK.begin();
   }

   @Inject(
      method = {"orientCamera"},
      at = {@At("RETURN")}
   )
   private void aetheris$freeLookCameraEnd(float partialTicks, CallbackInfo ci) {
      Features.FREE_LOOK.end();
   }

   @Inject(
      method = {"updateFogColor"},
      at = {@At("HEAD")}
   )
   private void aetheris$freeLookFog(float partialTicks, CallbackInfo ci) {
      Features.FREE_LOOK.begin();
   }

   @Inject(
      method = {"updateFogColor"},
      at = {@At("RETURN")}
   )
   private void aetheris$freeLookFogEnd(float partialTicks, CallbackInfo ci) {
      Features.FREE_LOOK.end();
   }
}
