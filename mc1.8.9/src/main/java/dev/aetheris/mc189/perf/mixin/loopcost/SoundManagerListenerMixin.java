package dev.aetheris.mc189.perf.mixin.loopcost;

import net.minecraft.unmapped.C_03111506;
import net.minecraft.unmapped.C_40996800;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03111506.class})
public abstract class SoundManagerListenerMixin {
   private static final long MIN_INTERVAL_NANOS = 5000000L;
   private long aetheris$lastListenerUpdate;

   @Inject(
      method = {"setListener"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$throttleListener(C_40996800 player, float partialTicks, CallbackInfo ci) {
      long now = System.nanoTime();
      if (now - this.aetheris$lastListenerUpdate < 5000000L) {
         ci.cancel();
      } else {
         this.aetheris$lastListenerUpdate = now;
      }
   }
}
