package dev.aetheris.mc189.perf.mixin.parallel;

import dev.aetheris.mc189.arc.ParallelEntities;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_32232284.class},
   priority = 900
)
public abstract class RenderManagerParallelMixin {
   @Inject(
      method = {"renderEntityStatic"},
      at = {@At("HEAD")}
   )
   private void aetheris$parReach(C_42232651 entity, float partialTicks, boolean hideDebugBox, CallbackInfoReturnable<Boolean> cir) {
      if (ParallelEntities.window) {
         ParallelEntities.reach(entity);
      }
   }
}
