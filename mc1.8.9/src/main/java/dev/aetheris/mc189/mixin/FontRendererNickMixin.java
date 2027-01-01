package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_23014920;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_23014920.class})
public abstract class FontRendererNickMixin {
   @ModifyVariable(
      method = {"drawString(Ljava/lang/String;FFIZ)I"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private String aetheris$draw(String text) {
      return Features.NICK_HIDER.apply(text);
   }

   @ModifyVariable(
      method = {"getStringWidth"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private String aetheris$width(String text) {
      return Features.NICK_HIDER.apply(text);
   }

   @ModifyVariable(
      method = {"trimStringToWidth(Ljava/lang/String;IZ)Ljava/lang/String;"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private String aetheris$trim(String text) {
      return Features.NICK_HIDER.apply(text);
   }

   @ModifyVariable(
      method = {"listFormattedStringToWidth"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private String aetheris$wrap(String text) {
      return Features.NICK_HIDER.apply(text);
   }
}
