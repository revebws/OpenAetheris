package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_02954055;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({C_02954055.class})
public abstract class CustomArmorGlintMixin {
   @ModifyArg(
      method = {"renderGlint"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V",
         ordinal = 1
      )},
      index = 0
   )
   private float aetheris$armorGlintRed(float vanilla) {
      return Features.CUSTOM_GLINT.armorChannel(0, vanilla);
   }

   @ModifyArg(
      method = {"renderGlint"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V",
         ordinal = 1
      )},
      index = 1
   )
   private float aetheris$armorGlintGreen(float vanilla) {
      return Features.CUSTOM_GLINT.armorChannel(1, vanilla);
   }

   @ModifyArg(
      method = {"renderGlint"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;color(FFFF)V",
         ordinal = 1
      )},
      index = 2
   )
   private float aetheris$armorGlintBlue(float vanilla) {
      return Features.CUSTOM_GLINT.armorChannel(2, vanilla);
   }

   @ModifyArg(
      method = {"renderGlint"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/GlStateManager;translate(FFF)V"
      )},
      index = 1
   )
   private float aetheris$armorGlintScroll(float vanilla) {
      return Features.CUSTOM_GLINT.armorScroll(vanilla);
   }
}
