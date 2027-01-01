package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_23730550;
import net.minecraft.unmapped.C_37334942;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37334942.class})
public abstract class SelfRideMixin {
   @Shadow
   private int f_06569193;
   @Shadow
   private int f_83300463;
   @Shadow
   private int f_70050495;

   @Inject(
      method = {"processPacket(Lnet/minecraft/network/play/INetHandlerPlayClient;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$notItself(C_23730550 handler, CallbackInfo ci) {
      if (this.f_06569193 == 0 && this.f_83300463 == this.f_70050495) {
         ci.cancel();
      }
   }
}
