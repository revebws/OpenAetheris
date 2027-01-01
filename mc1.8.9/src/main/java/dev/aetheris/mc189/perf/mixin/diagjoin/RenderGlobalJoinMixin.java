package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_24384787.class},
   priority = 900
)
public abstract class RenderGlobalJoinMixin {
   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginEntities(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.ENTITIES);
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$endEntities(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.ENTITIES);
   }

   @Inject(
      method = {"setWorldAndLoadRenderers"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginRenderers(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.RENDERERS);
   }

   @Inject(
      method = {"setWorldAndLoadRenderers"},
      at = {@At("RETURN")}
   )
   private void aetheris$endRenderers(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.RENDERERS);
   }

   @Inject(
      method = {"loadRenderers"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginLoadRenderers(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.LOADRENDERERS);
   }

   @Inject(
      method = {"loadRenderers"},
      at = {@At("RETURN")}
   )
   private void aetheris$endLoadRenderers(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.LOADRENDERERS);
   }

   @Inject(
      method = {"setupTerrain"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginTerrain(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.TERRAIN);
   }

   @Inject(
      method = {"setupTerrain"},
      at = {@At("RETURN")}
   )
   private void aetheris$endTerrain(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.TERRAIN);
   }
}
