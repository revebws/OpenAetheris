package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_72211503;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_72211503.class})
public abstract class ShadersFluidShadeMixin {
   @ModifyExpressionValue(
      method = {"renderFluid"},
      at = {@At(
         value = "CONSTANT",
         args = {"floatValue=0.5"},
         ordinal = 0
      ), @At(
         value = "CONSTANT",
         args = {"floatValue=0.8"},
         ordinal = 0
      ), @At(
         value = "CONSTANT",
         args = {"floatValue=0.6"},
         ordinal = 0
      )}
   )
   private float aetheris$flatFluid(float shade) {
      return Shaders.flatFaces() ? 1.0F : shade;
   }
}
