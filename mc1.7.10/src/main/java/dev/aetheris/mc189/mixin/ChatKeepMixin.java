package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_51094326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({Minecraft.class})
public abstract class ChatKeepMixin {
   @WrapWithCondition(
      method = {"displayGuiScreen"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiNewChat;clearChatMessages()V"
      )}
   )
   private boolean aetheris$keepChat(C_51094326 chat) {
      return !Features.CHAT.keeps();
   }
}
