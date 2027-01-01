package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.aetheris.module.AnimationsModule;
import net.minecraft.unmapped.C_02954055;
import net.minecraft.unmapped.C_19880201;
import net.minecraft.unmapped.C_42537896;
import net.minecraft.unmapped.C_71252617;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_86719536;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_71252617.class})
public abstract class RendererLivingEntityAnimationsMixin {
   @ModifyExpressionValue(
      method = {"renderLayers"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/entity/layers/LayerRenderer;shouldCombineTextures()Z"
      )}
   )
   private boolean aetheris$displayLayerHurtTint(
      boolean combine,
      C_74425583 entity,
      float limbSwing,
      float limbSwingAmount,
      float partialTicks,
      float ageInTicks,
      float yaw,
      float pitch,
      float scale,
      @Local C_19880201<?> layer
   ) {
      if ((entity.f_51635995 > 0 || entity.f_74213954 > 0) && (layer instanceof C_02954055 || layer instanceof C_86719536 || layer instanceof C_42537896)) {
         AnimationsModule animations = AnimationsModule.active();
         if (animations != null && animations.damage.get()) {
            return true;
         }
      }

      return combine;
   }
}
