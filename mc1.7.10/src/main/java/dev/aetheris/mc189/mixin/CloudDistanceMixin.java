package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.render.CloudFog;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_03140863.class})
public abstract class CloudDistanceMixin {
   @WrapOperation(
      method = {"renderCloudsCheck"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/renderer/EntityRenderer;setupFog(IF)V"
      )}
   )
   private void aetheris$cloudFog(C_03140863 renderer, int pass, float partialTicks, Operation<Void> original) {
      CloudFog.clouds = true;

      try {
         original.call(renderer, pass, partialTicks);
      } finally {
         CloudFog.clouds = false;
      }
   }

   @ModifyArg(
      method = {"setupFog"},
      index = 1,
      at = {@At(
         value = "INVOKE",
         ordinal = 13,
         target = "Lorg/lwjgl/opengl/GL11;glFogf(IF)V",
         remap = false
      )}
   )
   private float aetheris$cloudFogStart(float start) {
      float blocks = CloudFog.clouds ? CloudFog.blocks() : 0.0F;
      return blocks > 0.0F ? blocks * 0.75F : start;
   }

   @ModifyArg(
      method = {"setupFog"},
      index = 1,
      at = {@At(
         value = "INVOKE",
         ordinal = 14,
         target = "Lorg/lwjgl/opengl/GL11;glFogf(IF)V",
         remap = false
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
}
