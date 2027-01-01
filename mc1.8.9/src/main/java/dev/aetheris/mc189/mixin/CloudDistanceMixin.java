package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.render.CloudFog;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class CloudDistanceMixin {
   @Inject(
      method = {"renderCloudsCheck"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;setupFog(IF)V"
      )}
   )
   private void aetheris$cloudFogEnter(C_24384787 rg, float partialTicks, int pass, CallbackInfo ci) {
      CloudFog.clouds = true;
   }

   @Inject(
      method = {"renderCloudsCheck"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/EntityRenderer;setupFog(IF)V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$cloudFogLeave(C_24384787 rg, float partialTicks, int pass, CallbackInfo ci) {
      CloudFog.clouds = false;
   }

   @ModifyArg(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;setFogStart(F)V",
         ordinal = 3
      )}
   )
   private float aetheris$cloudFogStart(float start) {
      float blocks = CloudFog.clouds ? CloudFog.blocks() : 0.0F;
      return blocks > 0.0F ? blocks * 0.75F : start;
   }

   @ModifyArg(
      method = {"setupFog"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;setFogEnd(F)V",
         ordinal = 3
      )}
   )
   private float aetheris$cloudFogEnd(float end) {
      if (!CloudFog.clouds) {
         return end;
      } else {
         float blocks = CloudFog.blocks();
         CloudFog.lastEnd = blocks;
         return blocks > 0.0F ? blocks : end;
      }
   }

   @ModifyArg(
      method = {"renderCloudsCheck"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/util/glu/Project;gluPerspective(FFFF)V",
         ordinal = 0
      )},
      index = 3
   )
   private float aetheris$cloudFar(float far) {
      float clip = Shaders.clipDistance(far / 4.0F, Minecraft.m_20213497());
      return Math.max(clip > 0.0F ? clip * 4.0F : far, CloudFog.blocks() * 1.5F);
   }
}
