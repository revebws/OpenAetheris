package dev.aetheris.mc189.perf.mixin.nametags;

import dev.aetheris.mc189.perf.limits.NameTagBatch;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53593123;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_53593123.class})
public abstract class RenderLabelMixin {
   @Inject(
      method = {"renderLivingLabel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$recordLabel(C_42232651 entity, String str, double x, double y, double z, int maxDistance, CallbackInfo ci) {
      if (NameTagBatch.record(((C_53593123)(Object)this).m_92313062(), entity, str, x, y, z, maxDistance)) {
         ci.cancel();
      }
   }
}
