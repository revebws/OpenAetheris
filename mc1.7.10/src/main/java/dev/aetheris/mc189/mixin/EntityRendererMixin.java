package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc1710.WorldVisuals;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.render.CloudFog;
import dev.aetheris.mc189.render.FarPlane;
import dev.aetheris.mc189.render.Fullbright;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererMixin {
   @Shadow
   private Minecraft f_61271335;
   @Shadow
   @Final
   private int[] f_98724726;
   @Shadow
   private float f_67645408;

   @ModifyExpressionValue(
      method = {"setupCameraTransform"},
      at = {@At(
         value = "CONSTANT",
         args = {"floatValue=2.0"}
      )}
   )
   private float aetheris$farPlane(float factor) {
      float far = FarPlane.factor(this.f_67645408, factor);
      return Math.max(far, CloudFog.blocks() * 1.5F / this.f_67645408);
   }

   @Inject(
      method = {"updateLightmap"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/texture/DynamicTexture;updateDynamicTexture()V"
      )}
   )
   private void aetheris$fullbright(float partialTicks, CallbackInfo ci) {
      Fullbright.beforeLightmapUpload(this.f_98724726);
   }

   @Inject(
      method = {"setupFog"},
      at = {@At("HEAD")}
   )
   private void aetheris$decideFog(int startCoords, float partialTicks, CallbackInfo ci) {
      WorldVisuals.setupFog(this.f_61271335, partialTicks);
   }

   @WrapWithCondition(
      method = {"renderWorld", "renderCloudsCheck"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glEnable(I)V",
         remap = false
      )}
   )
   private boolean aetheris$fogOn(int capability) {
      return WorldVisuals.enables(capability);
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At("RETURN")}
   )
   private void aetheris$worldDrawn(float partialTicks, long deadline, CallbackInfo ci) {
      AetherisClient.suppressFog = false;
   }
}
