package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.AetherisClient;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_88014908.class})
public abstract class SignNoticeMixin {
   @WrapWithCondition(
      method = {"handleUpdateSign"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/entity/EntityPlayerSP;addChatMessage(Lnet/minecraft/util/IChatComponent;)V"
      )}
   )
   private boolean aetheris$notInChat(C_57778754 player, C_95231345 message) {
      AetherisClient.LOGGER.debug("{}", message.m_30058393());
      return false;
   }
}
