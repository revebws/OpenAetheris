package dev.aetheris.mc1710.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_92207510;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_76792751.class})
abstract class VSyncSavedMixin {
   @ModifyExpressionValue(
      method = {"saveOptions"},
      at = {@At(
         value = "FIELD",
         opcode = 180,
         target = "Lnet/minecraft/client/settings/GameSettings;limitFramerate:I"
      )}
   )
   private int aetheris$unlimited(int limit) {
      return limit > 0 ? limit : (int)C_92207510.f_94800606.m_82024153();
   }
}
