package dev.aetheris.mc189.mixin;

import dev.aetheris.ui.TextWrap;
import net.minecraft.unmapped.C_23014920;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_23014920.class})
public abstract class FontRendererWrapMixin {
   @Shadow
   private int m_66891183(String text, int width) {
      throw new AssertionError();
   }

   @Inject(
      method = {"wrapFormattedStringToWidth"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$wrap(String text, int width, CallbackInfoReturnable<String> cir) {
      cir.setReturnValue(TextWrap.wrap(text, width, (line, room) -> this.m_66891183(line, room)));
   }
}
