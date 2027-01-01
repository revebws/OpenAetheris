package dev.aetheris.mc189.perf.mixin.diaglight;

import dev.aetheris.mc189.diag.LightCost;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_14917579.class},
   priority = 1900
)
public abstract class ChunkLightCostMixin {
   @Shadow
   @Final
   private C_64041439 f_46737896;

   @Inject(
      method = {"fillChunk"},
      at = {@At("RETURN")}
   )
   private void aetheris$arrived(byte[] data, int sections, boolean full, CallbackInfo ci) {
      if (this.f_46737896 != null && this.f_46737896.f_50876584) {
         LightCost.filled((C_14917579)(Object)this);
      }
   }
}
