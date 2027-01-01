package dev.aetheris.mc189.mixin;

import dev.aetheris.core.AetherisCore;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class HurtCamMixin {
   @Inject(
      method = {"hurtCameraEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noHurtCam(float partialTicks, CallbackInfo ci) {
      AetherisCore core = AetherisCore.get();
      if (core != null && core.hurtCam.scale() == 0.0F) {
         ci.cancel();
      }
   }

   @ModifyArg(
      method = {"hurtCameraEffect"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V",
         remap = false
      )},
      index = 0
   )
   private float aetheris$scaleTilt(float angle, float x, float y, float z) {
      AetherisCore core = AetherisCore.get();
      return z != 0.0F && core != null ? angle * core.hurtCam.scale() : angle;
   }
}
