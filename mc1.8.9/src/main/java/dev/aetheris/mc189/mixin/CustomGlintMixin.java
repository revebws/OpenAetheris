package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_84615110;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_84615110.class})
public abstract class CustomGlintMixin {
   @ModifyExpressionValue(
      method = {"renderEffect"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=-8372020"}
      )}
   )
   private int aetheris$glintColor(int vanilla) {
      return Features.CUSTOM_GLINT.itemColor(vanilla);
   }

   @ModifyExpressionValue(
      method = {"renderEffect"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;getSystemTime()J"
      )}
   )
   private long aetheris$glintTime(long time) {
      return Features.CUSTOM_GLINT.clock(time);
   }
}
