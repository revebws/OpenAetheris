package dev.aetheris.mc1710.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.settings.ClientLimits;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03140863.class})
abstract class VSyncChunkTimeMixin {
   @ModifyExpressionValue(
      method = {"updateCameraAndRender"},
      at = {@At(
         value = "FIELD",
         opcode = 180,
         target = "Lnet/minecraft/client/settings/GameSettings;limitFramerate:I"
      )}
   )
   private int aetheris$limit(int limit) {
      return limit > 0 ? limit : Math.max(30, ClientLimits.menuLimit(0));
   }
}
