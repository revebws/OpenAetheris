package dev.aetheris.mc189.perf.mixin.modeldirect;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.arc.ModelDirect;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_42875126;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_42875126.class})
public abstract class ModelArmorStandModelDirectMixin {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$direct(C_42232651 entity, float a, float b, float c, float d, float f, float scale, CallbackInfo ci) {
      if (EntityCapture.clientRecording() && ModelDirect.stand((C_42875126)(Object)this, entity, a, b, c, d, f, scale)) {
         ci.cancel();
      }
   }
}
