package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.render.HurtTint;
import net.minecraft.unmapped.C_71252617;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_71252617.class})
public abstract class HitColorMixin {
   private static final String COLOR = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V";

   @WrapOperation(
      method = {"renderF"},
      at = {@At(
         value = "INVOKE",
         ordinal = 3,
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         remap = false
      ), @At(
         value = "INVOKE",
         ordinal = 4,
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         remap = false
      )},
      expect = 2
   )
   private void aetheris$flash(float light, float green, float blue, float alpha, Operation<Void> original) {
      if (Features.HIT_COLOR.isEnabled()) {
         original.call(light * HurtTint.r, light * HurtTint.g, light * HurtTint.b, HurtTint.a);
      } else {
         original.call(light, green, blue, alpha);
      }
   }
}
