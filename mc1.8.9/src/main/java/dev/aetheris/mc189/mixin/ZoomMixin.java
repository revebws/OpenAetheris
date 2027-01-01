package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_35412243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_03140863.class})
public abstract class ZoomMixin {
   @Inject(
      method = {"updateCameraAndRender"},
      at = {@At("HEAD")}
   )
   private void aetheris$zoomFrame(float partialTicks, long nanoTime, CallbackInfo ci) {
      Features.ZOOM.frame(Minecraft.m_20213497());
      Features.CHAT.frame(Minecraft.m_20213497());
   }

   @Inject(
      method = {"getFOVModifier"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void aetheris$zoomFov(float partialTicks, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
      float level = Features.ZOOM.level();
      if (useFovSetting && level > 1.0F) {
         cir.setReturnValue(cir.getReturnValueF() / level);
      }
   }

   @WrapWithCondition(
      method = {"renderHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItemInFirstPerson(F)V"
      )}
   )
   private boolean aetheris$zoomHand(C_35412243 renderer, float partialTicks) {
      return !Features.ZOOM.hideHand();
   }

   @ModifyArg(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityPlayerSP;setAngles(FF)V"
      )},
      index = 0
   )
   private float aetheris$zoomYaw(float yaw) {
      return yaw * Features.ZOOM.mouseScale();
   }

   @ModifyArg(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityPlayerSP;setAngles(FF)V"
      )},
      index = 1
   )
   private float aetheris$zoomPitch(float pitch) {
      return pitch * Features.ZOOM.mouseScale();
   }
}
