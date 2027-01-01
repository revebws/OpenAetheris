package dev.aetheris.mc189.perf.mixin.nativemesh;

import dev.aetheris.mc189.bench.MeshPairs;
import net.minecraft.unmapped.C_29144146;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_29144146.class})
public abstract class IntegratedServerNativeMeshMixin {
   @Inject(
      method = {"tick"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$benchHold(CallbackInfo ci) {
      if (MeshPairs.serverHold) {
         ci.cancel();
      }
   }
}
