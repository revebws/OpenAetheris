package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.unmapped.C_76093612;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_76093612.class})
public abstract class UnknownTradeItemMixin {
   @ModifyExpressionValue(
      method = {"readFromBuf"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/PacketBuffer;readItemStackFromBuffer()Lnet/minecraft/item/ItemStack;"
      )}
   )
   private static C_88708284 aetheris$knownItem(C_88708284 stack) {
      return stack != null && stack.m_23235460() != null ? stack : null;
   }
}
