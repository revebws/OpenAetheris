package dev.aetheris.mc189.perf.mixin.modeldirect;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.arc.ModelDirect;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_82280655;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_82280655.class})
public abstract class ModelBipedModelDirectMixin {
   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$direct(C_42232651 entity, float a, float b, float c, float d, float f, float scale, CallbackInfo ci) {
      if (EntityCapture.clientRecording() && ModelDirect.biped((C_82280655)(Object)this, entity, a, b, c, d, f, scale)) {
         ci.cancel();
      }
   }
}
