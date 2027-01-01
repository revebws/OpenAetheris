package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.hud.Overlay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_51094326;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_51094326.class})
public abstract class ChatPlaceMixin {
   @ModifyVariable(
      method = {"getChatComponent"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private int aetheris$mouseX(int mouseX) {
      return Overlay.chatMouseX(Minecraft.m_20213497(), mouseX);
   }

   @ModifyVariable(
      method = {"getChatComponent"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 1
   )
   private int aetheris$mouseY(int mouseY) {
      return Overlay.chatMouseY(Minecraft.m_20213497(), mouseY);
   }
}
