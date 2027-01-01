package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.unmapped.C_24757723;
import net.minecraft.unmapped.C_69136080;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_24757723.class})
public abstract class MissingTextMixin {
   @ModifyReturnValue(
      method = {"getDisplayName"},
      at = {@At("RETURN")}
   )
   private C_95231345 aetheris$title(C_95231345 title) {
      return (C_95231345)(title == null ? new C_69136080("") : title);
   }
}
