package dev.aetheris.mc189.perf.mixin.diagsection;

import dev.aetheris.mc189.diag.SectionCost;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_68333747.class},
   priority = 1900
)
public abstract class RenderChunkSectionCostMixin {
   @Inject(
      method = {"setNeedsUpdate"},
      at = {@At("HEAD")}
   )
   private void aetheris$mark(boolean needed, CallbackInfo ci) {
      SectionCost.mark((C_68333747)(Object)this, needed);
   }
}
