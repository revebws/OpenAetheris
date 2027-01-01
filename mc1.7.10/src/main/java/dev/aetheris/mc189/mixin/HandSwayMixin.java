package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_35412243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_35412243.class})
public abstract class HandSwayMixin {
   private static final String ROTATE = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V";

   @ModifyArg(
      method = {"renderHandF"},
      at = {@At(
         value = "INVOKE",
         ordinal = 2,
         target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V",
         remap = false
      )},
      index = 0
   )
   private float aetheris$swayUp(float angle) {
      return angle * Features.VIEW_BOBBING.sway();
   }

   @ModifyArg(
      method = {"renderHandF"},
      at = {@At(
         value = "INVOKE",
         ordinal = 3,
         target = "Lorg/lwjgl/opengl/GL11;glRotatef(FFFF)V",
         remap = false
      )},
      index = 0
   )
   private float aetheris$swayAside(float angle) {
      return angle * Features.VIEW_BOBBING.sway();
   }
}
