package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.gui.Backdrop;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_85740840.class})
public abstract class GuiBackgroundMixin {
   @ModifyArg(
      method = {"drawWorldBackground"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiScreen;drawGradientRect(IIIIII)V"
      )},
      index = 4
   )
   private int aetheris$shadeTop(int argb) {
      return Backdrop.colour(argb);
   }

   @ModifyArg(
      method = {"drawWorldBackground"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiScreen;drawGradientRect(IIIIII)V"
      )},
      index = 5
   )
   private int aetheris$shadeBottom(int argb) {
      return Backdrop.colour(argb);
   }
}
