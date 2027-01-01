package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class ShadersRenderGlobalMixin {
   @Inject(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/renderer/GlStateManager;disableFog()V"
      )}
   )
   private void aetheris$shadersHorizon(float partialTicks, int pass, CallbackInfo ci) {
      Shaders.horizon();
   }

   @Inject(
      method = {"renderSky(FI)V"},
      at = {@At(
         value = "INVOKE",
         ordinal = 4,
         target = "Lnet/minecraft/client/renderer/GlStateManager;rotate(FFFF)V"
      )}
   )
   private void aetheris$shadersSunPath(float partialTicks, int pass, CallbackInfo ci) {
      float r = Shaders.sunPathRotation();
      if (r != 0.0F) {
         C_37925375.m_51248307(r, 0.0F, 0.0F, 1.0F);
      }
   }

   @Inject(
      method = {"renderWorldBorder"},
      at = {@At("HEAD")}
   )
   private void aetheris$shadersBorderBegin(C_42232651 view, float partialTicks, CallbackInfo ci) {
      Shaders.worldBorder(true);
   }

   @Inject(
      method = {"renderWorldBorder"},
      at = {@At("RETURN")}
   )
   private void aetheris$shadersBorderEnd(C_42232651 view, float partialTicks, CallbackInfo ci) {
      Shaders.worldBorder(false);
   }
}
