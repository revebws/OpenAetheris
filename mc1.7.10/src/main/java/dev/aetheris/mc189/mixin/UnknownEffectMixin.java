package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_23730550;
import net.minecraft.unmapped.C_26792765;
import net.minecraft.unmapped.C_26934808;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_26792765.class})
public abstract class UnknownEffectMixin {
   @Shadow
   private byte f_07959149;

   @Inject(
      method = {"processPacket(Lnet/minecraft/network/play/INetHandlerPlayClient;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$knownEffect(C_23730550 handler, CallbackInfo ci) {
      if (this.f_07959149 < 0 || this.f_07959149 >= C_26934808.f_21633586.length || C_26934808.f_21633586[this.f_07959149] == null) {
         ci.cancel();
      }
   }
}
