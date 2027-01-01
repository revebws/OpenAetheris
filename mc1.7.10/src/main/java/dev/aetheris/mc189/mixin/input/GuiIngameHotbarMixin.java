package dev.aetheris.mc189.mixin.input;

import dev.aetheris.mc189.input.HotbarKeys;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_97866173.class})
public abstract class GuiIngameHotbarMixin {
   @Shadow
   @Final
   private Minecraft f_18124716;

   @ModifyArg(
      method = {"renderGameOverlay"},
      index = 0,
      at = {@At(
         value = "INVOKE",
         ordinal = 1,
         target = "Lnet/minecraft/client/gui/GuiIngame;drawTexturedModalRect(IIIIII)V"
      )}
   )
   private int aetheris$selection(int x) {
      return x + HotbarKeys.ahead(this.f_18124716) * 20;
   }
}
