package dev.aetheris.mc189.mixin.fixes;

import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_76792751;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_76792751.class})
public abstract class UnknownKeyDownMixin {
   @Inject(
      method = {"isKeyDown"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$unknown(C_23708450 key, CallbackInfoReturnable<Boolean> cir) {
      if (key.m_31350030() >= 256) {
         cir.setReturnValue(key.m_70603120());
      }
   }
}
