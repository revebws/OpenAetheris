package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_35412243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_35412243.class})
public abstract class LowFireMixin {
   @ModifyArg(
      method = {"renderFireInFirstPerson"},
      index = 1,
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glTranslatef(FFF)V",
         remap = false
      )}
   )
   private float aetheris$flameY(float y) {
      return Features.LOW_FIRE.flameY(y);
   }

   @ModifyArg(
      method = {"renderFireInFirstPerson"},
      index = 3,
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         remap = false
      )}
   )
   private float aetheris$flameAlpha(float alpha) {
      return Features.LOW_FIRE.flameAlpha(alpha);
   }
}
