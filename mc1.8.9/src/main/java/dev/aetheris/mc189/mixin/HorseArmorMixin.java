package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.unmapped.C_44722841;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_44722841.class})
abstract class HorseArmorMixin {
   @ModifyExpressionValue(
      method = {"setHorseTexturePaths"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/passive/EntityHorse;getHorseArmorIndexSynced()I"
      )}
   )
   private int aetheris$noneBelow(int armor) {
      return Math.max(armor, 0);
   }
}
