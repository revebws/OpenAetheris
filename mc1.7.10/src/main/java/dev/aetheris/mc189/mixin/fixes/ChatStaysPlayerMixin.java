package dev.aetheris.mc189.mixin.fixes;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import dev.aetheris.mc189.fixes.ChatStays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_57778754.class})
public abstract class ChatStaysPlayerMixin {
   @WrapWithCondition(
      method = {"closeScreen", "onLivingUpdate"},
      expect = 2,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;displayGuiScreen(Lnet/minecraft/client/gui/GuiScreen;)V"
      )}
   )
   private boolean aetheris$notTheChat(Minecraft mc, C_85740840 next) {
      return next != null || ChatStays.mayClose(mc.f_70816363);
   }
}
