package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_53593123.class})
public abstract class RenderLabelLookMixin {
   @ModifyExpressionValue(
      method = {"renderLivingLabel"},
      at = {@At(
         value = "CONSTANT",
         args = {"floatValue=0.25"}
      )}
   )
   private float aetheris$background(float alpha) {
      return Features.NAMETAGS.backgroundAlpha();
   }

   @WrapWithCondition(
      method = {"renderLivingLabel"},
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/gui/FontRenderer;drawString(Ljava/lang/String;III)I"
      )}
   )
   private boolean aetheris$text(C_23014920 font, String text, int x, int y, int color) {
      if (Features.NAMETAGS.shadow()) {
         font.drawString(text, x, y, color, true);
         return false;
      } else {
         return true;
      }
   }
}
