package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_76333330;
import net.minecraft.unmapped.C_95231345;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_76333330.class})
public abstract class SplitLongTextMixin {
   private static final int PIECE = 256;

   @WrapOperation(
      method = {"splitText"},
      at = {@At(
         value = "INVOKE",
         ordinal = 0,
         target = "Lnet/minecraft/client/gui/FontRenderer;getStringWidth(Ljava/lang/String;)I"
      )}
   )
   private static int aetheris$untilTooWide(C_23014920 font, String text, Operation<Integer> original, C_95231345 message, int room) {
      for (int end = 256; end < text.length(); end *= 2) {
         int width = original.call(font, text.substring(0, end));
         if (width > room) {
            return width;
         }
      }

      return original.call(font, text);
   }
}
