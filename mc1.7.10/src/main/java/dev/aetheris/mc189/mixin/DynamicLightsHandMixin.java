package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.features.DynamicLights;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_35412243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_35412243.class})
public abstract class DynamicLightsHandMixin {
   @ModifyExpressionValue(
      method = {"renderHandF"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/WorldClient;getCombinedLight(IIII)I"
      )}
   )
   private int aetheris$movingLights(int light) {
      return DynamicLights.light(light, Minecraft.m_20213497().f_28396371);
   }
}
