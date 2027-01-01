package dev.aetheris.mc189.perf.mixin.diagframe;

import dev.aetheris.mc189.diag.FrameCost;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_24384787.class},
   priority = 1900
)
public abstract class RenderGlobalFrameCostMixin {
   @Unique
   private long aetheris$loopStart;

   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$frameCostStart(C_42232651 view, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      this.aetheris$loopStart = FrameCost.begin();
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$frameCostEnd(C_42232651 view, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      FrameCost.end(FrameCost.Item.ENTITY_LOOP, this.aetheris$loopStart);
   }
}
