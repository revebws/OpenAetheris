package dev.aetheris.mc189.perf.mixin.parallel;

import dev.aetheris.mc189.arc.ParallelEntities;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class EntityRendererParallelMixin {
   @Shadow
   private Minecraft f_61271335;

   @Inject(
      method = {"renderWorldPass"},
      at = {@At("HEAD")}
   )
   private void aetheris$parEarly(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      if (pass != 1) {
         ParallelEntities.early(this.f_61271335, partialTicks);
      }
   }
}
