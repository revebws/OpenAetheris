package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_55778845;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_55778845.class})
public abstract class UnknownBeaconEffectMixin {
   @ModifyExpressionValue(
      method = {"updateScreen"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/tileentity/TileEntityBeacon;getPrimaryEffect()I",
         ordinal = 1
      )}
   )
   private int aetheris$knownEffect(int id) {
      return id < C_26934808.f_21633586.length && (id <= 0 || C_26934808.f_21633586[id] != null) ? id : 0;
   }
}
