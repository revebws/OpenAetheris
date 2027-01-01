package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.unmapped.C_21829382;
import net.minecraft.unmapped.C_75191757;
import net.minecraft.unmapped.C_78726810;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_21829382.class, C_75191757.class, C_78726810.class})
public abstract class UnknownItemMixin {
   @ModifyExpressionValue(
      method = {"readPacketData"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/network/PacketBuffer;readItemStackFromBuffer()Lnet/minecraft/item/ItemStack;"
      )}
   )
   private C_88708284 aetheris$knownItem(C_88708284 stack) {
      return stack != null && stack.m_23235460() != null ? stack : null;
   }
}
