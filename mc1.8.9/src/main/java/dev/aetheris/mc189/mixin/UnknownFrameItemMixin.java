package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.unmapped.C_26894433;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_26894433.class})
public abstract class UnknownFrameItemMixin {
   @ModifyReturnValue(
      method = {"getDisplayedItem"},
      at = {@At("RETURN")}
   )
   private C_88708284 aetheris$knownItem(C_88708284 stack) {
      return stack != null && stack.m_23235460() != null ? stack : null;
   }
}
