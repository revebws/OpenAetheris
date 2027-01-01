package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_61390454;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_61390454.class},
   priority = 900
)
public abstract class ViewFrustumJoinMixin {
   @Inject(
      method = {"createRenderChunks"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginCreate(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.FRUSTUM);
   }

   @Inject(
      method = {"createRenderChunks"},
      at = {@At("RETURN")}
   )
   private void aetheris$endCreate(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.FRUSTUM);
   }

   @Inject(
      method = {"deleteGlResources"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginDelete(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.UNLOAD);
   }

   @Inject(
      method = {"deleteGlResources"},
      at = {@At("RETURN")}
   )
   private void aetheris$endDelete(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.UNLOAD);
   }
}
