package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.fixes.ChatStays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_88014908.class})
public abstract class ChatStaysWorldMixin {
   @Shadow
   private Minecraft f_19313046;

   @ModifyArg(
      method = {"handlePlayerPosLook"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;displayGuiScreen(Lnet/minecraft/client/gui/GuiScreen;)V"
      )}
   )
   private C_85740840 aetheris$chatAgain(C_85740840 next) {
      return ChatStays.afterTerrain(this.f_19313046.f_70816363, next, this.f_19313046.f_28396371.m_09697920() > 0.0F);
   }
}
