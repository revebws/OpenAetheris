package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.aetheris.mc189.features.DynamicLights;
import net.minecraft.unmapped.C_23527099;
import net.minecraft.unmapped.C_35412243;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_35412243.class})
public abstract class DynamicLightsHandMixin {
   @ModifyExpressionValue(
      method = {"setLightMapFromPlayer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/WorldClient;getCombinedLight(Lnet/minecraft/util/BlockPos;I)I"
      )}
   )
   private int aetheris$movingLights(int light, @Local(argsOnly = true) C_23527099 player) {
      return DynamicLights.light(light, player);
   }
}
