package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_35412243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_35412243.class})
public abstract class HandSwayMixin {
   @ModifyArg(
      method = {"rotateWithPlayerRotations"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;rotate(FFFF)V"
      )},
      index = 0
   )
   private float aetheris$sway(float angle) {
      return angle * Features.VIEW_BOBBING.sway();
   }
}
