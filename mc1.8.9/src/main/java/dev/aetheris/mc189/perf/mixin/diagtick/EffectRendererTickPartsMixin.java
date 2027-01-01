package dev.aetheris.mc189.perf.mixin.diagtick;

import dev.aetheris.mc189.diag.TickCost;
import net.minecraft.unmapped.C_16190149;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_16190149.class},
   priority = 1900
)
public abstract class EffectRendererTickPartsMixin {
   @Unique
   private long aetheris$particlesStart;

   @Inject(
      method = {"updateEffects"},
      at = {@At("HEAD")}
   )
   private void aetheris$particlesCostStart(CallbackInfo ci) {
      this.aetheris$particlesStart = TickCost.begin();
   }

   @Inject(
      method = {"updateEffects"},
      at = {@At("RETURN")}
   )
   private void aetheris$particlesCostEnd(CallbackInfo ci) {
      TickCost.end(TickCost.Item.PARTICLES, this.aetheris$particlesStart);
   }
}
