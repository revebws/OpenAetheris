package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_16311865;
import net.minecraft.unmapped.C_97147141;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_16311865.class})
public abstract class TabStatsMixin {
   @ModifyReturnValue(
      method = {"getPlayerName"},
      at = {@At("RETURN")}
   )
   private String aetheris$stats(String row, C_97147141 info) {
      return Features.GAME_STATS.inTab(info, row);
   }
}
