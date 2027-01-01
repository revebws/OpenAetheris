package dev.aetheris.mc189.mixin.fixes;

import dev.aetheris.mc189.input.InputMethod;
import net.minecraft.unmapped.C_16178213;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16178213.class})
public abstract class InputMethodFieldMixin {
   @Shadow
   public abstract boolean m_88884748();

   @Shadow
   public abstract boolean m_83140144();

   @Inject(
      method = {"drawTextBox"},
      at = {@At("HEAD")}
   )
   private void aetheris$drawn(CallbackInfo ci) {
      if (this.m_88884748() && this.m_83140144()) {
         InputMethod.field();
      }
   }
}
