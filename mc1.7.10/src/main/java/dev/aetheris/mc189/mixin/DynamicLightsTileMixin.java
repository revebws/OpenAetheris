package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.aetheris.mc189.features.DynamicLights;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_73390696.class})
public abstract class DynamicLightsTileMixin {
   @ModifyExpressionValue(
      method = {"renderTileEntity"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;getCombinedLight(IIII)I"
      )}
   )
   private int aetheris$movingLights(int light, @Local(argsOnly = true) C_40735137 tile) {
      return DynamicLights.light(light, tile.f_07118142 + 0.5, tile.f_33969464 + 0.5, tile.f_77944174 + 0.5);
   }
}
