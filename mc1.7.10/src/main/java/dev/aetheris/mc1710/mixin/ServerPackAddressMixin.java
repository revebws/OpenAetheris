package dev.aetheris.mc1710.mixin;

import dev.aetheris.core.ServerPackAddress;
import net.minecraft.unmapped.C_02398648;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_02398648.class})
abstract class ServerPackAddressMixin {
   @Inject(
      method = {"downloadServerPack(Ljava/lang/String;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$checkPackAddress(String address, CallbackInfo ci) {
      if (!ServerPackAddress.allowed(address, null)) {
         ci.cancel();
      }
   }
}
