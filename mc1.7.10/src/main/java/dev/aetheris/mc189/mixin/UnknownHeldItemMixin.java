package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.unmapped.C_18608044;
import net.minecraft.unmapped.C_98888256;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_18608044.class})
public abstract class UnknownHeldItemMixin {
   @ModifyReturnValue(
      method = {"getCurrentItemID"},
      at = {@At("RETURN")}
   )
   private int aetheris$knownItem(int id) {
      return C_98888256.m_06629599(id) == null ? 0 : id;
   }
}
