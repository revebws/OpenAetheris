package dev.aetheris.mc189.perf.mixin.parallel;

import dev.aetheris.mc189.arc.ParallelEntities;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_93396801.class},
   priority = 900
)
public abstract class WorldRendererParallelMixin {
   @Inject(
      method = {"begin"},
      at = {@At("HEAD")}
   )
   private void aetheris$parBegin(int mode, C_26773790 format, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }
}
