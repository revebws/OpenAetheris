package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_13152511;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_53396390;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_03111506.class})
public abstract class SoundVolumesMixin {
   @Inject(
      method = {"getNormalizedVolume"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void aetheris$eventVolume(C_53396390 sound, C_13152511 entry, C_28706180 category, CallbackInfoReturnable<Float> cir) {
      float factor = Features.SOUNDS.factor(sound);
      if (factor != 1.0F) {
         cir.setReturnValue(cir.getReturnValueF() * factor);
      }
   }
}
