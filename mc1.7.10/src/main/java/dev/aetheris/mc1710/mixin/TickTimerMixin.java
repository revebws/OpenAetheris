package dev.aetheris.mc1710.mixin;

import dev.aetheris.mc1710.bench.AbShot;
import net.minecraft.unmapped.C_82837181;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_82837181.class})
abstract class TickTimerMixin {
   @Shadow
   public int f_92994442;

   @Inject(
      method = {"updateTimer"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$frozen(CallbackInfo ci) {
      if (AbShot.frozen) {
         this.f_92994442 = 0;
         ci.cancel();
      }
   }
}
