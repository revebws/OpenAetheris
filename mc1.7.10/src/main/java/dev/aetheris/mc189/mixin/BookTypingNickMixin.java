package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_88380901;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_88380901.class})
public abstract class BookTypingNickMixin {
   @WrapOperation(
      method = {"pageInsertIntoCurrent"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/FontRenderer;splitStringWidth(Ljava/lang/String;I)I"
      )}
   )
   private int aetheris$realHeight(C_23014920 font, String text, int width, Operation<Integer> height) {
      return Features.NICK_HIDER.real(() -> height.call(font, text, width));
   }
}
