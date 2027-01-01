package dev.aetheris.mc1710.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.unmapped.C_44722841;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_44722841.class})
abstract class HorseTextureMixin {
   @Shadow
   @Final
   private static String[] f_90032485;
   @Shadow
   @Final
   private static String[] f_40012969;
   @Shadow
   @Final
   private static String[] f_15344101;

   @ModifyExpressionValue(
      method = {"setHorseTexturePaths"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/passive/EntityHorse;getHorseVariant()I"
      )}
   )
   private int aetheris$knownVariant(int variant) {
      int color = variant & 0xFF;
      int markings = variant >> 8 & 0xFF;
      return (color < f_40012969.length ? color : 0) | (markings < f_15344101.length ? markings << 8 : 0);
   }

   @ModifyExpressionValue(
      method = {"setHorseTexturePaths"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/passive/EntityHorse;getHorseArmorIndexSynced()I"
      )}
   )
   private int aetheris$knownArmor(int armor) {
      return armor >= 0 && armor < f_90032485.length ? armor : 0;
   }
}
