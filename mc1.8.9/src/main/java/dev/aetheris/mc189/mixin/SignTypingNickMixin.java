package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_72410450;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_72410450.class})
public abstract class SignTypingNickMixin {
   @WrapOperation(
      method = {"keyTyped"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I"
      )}
   )
   private int aetheris$realWidth(C_23014920 font, String text, Operation<Integer> width) {
      return Features.NICK_HIDER.real(() -> width.call(font, text));
   }
}
