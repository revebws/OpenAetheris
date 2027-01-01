package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_94760802;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_94760802.class},
   priority = 900
)
public abstract class ModelRendererJoinMixin {
   @Inject(
      method = {"compileDisplayList"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginModel(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.MODEL);
   }

   @Inject(
      method = {"compileDisplayList"},
      at = {@At("RETURN")}
   )
   private void aetheris$endModel(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.MODEL);
   }
}
