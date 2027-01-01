package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_16311865;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {C_16311865.class},
   priority = 1100
)
public abstract class UserLogoTabMixin {
   @ModifyReturnValue(
      method = {"getPlayerName"},
      at = {@At("RETURN")}
   )
   private String aetheris$logo(String row, C_97147141 info) {
      return Features.USER_LOGO.row(info, row);
   }
}
