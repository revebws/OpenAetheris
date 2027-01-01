package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.HitSignal;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_74425583.class})
public abstract class ComboMixin {
   @Inject(
      method = {"handleStatusUpdate"},
      at = {@At("HEAD")}
   )
   private void aetheris$comboHurt(byte id, CallbackInfo ci) {
      if (id == 2) {
         HitSignal.hurt((C_42232651)(Object)this);
      }
   }
}
