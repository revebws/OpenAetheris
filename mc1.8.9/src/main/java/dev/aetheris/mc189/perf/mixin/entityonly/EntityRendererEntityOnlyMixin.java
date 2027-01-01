package dev.aetheris.mc189.perf.mixin.entityonly;

import dev.aetheris.mc189.arc.ArcEntityLoop;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererEntityOnlyMixin {
   @Inject(
      method = {"renderWorld"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$entityOnly(float partialTicks, long finishNanos, CallbackInfo ci) {
      if (ArcEntityLoop.gl((C_03140863)(Object)this, partialTicks)) {
         ci.cancel();
      }
   }
}
