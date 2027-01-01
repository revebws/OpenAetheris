package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_97595263;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_97595263.class})
public abstract class TeamColorMixin {
   @ModifyVariable(
      method = {"setChatFormat"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private C_49122968 aetheris$knownColour(C_49122968 colour) {
      return colour == null ? C_49122968.f_97748739 : colour;
   }
}
