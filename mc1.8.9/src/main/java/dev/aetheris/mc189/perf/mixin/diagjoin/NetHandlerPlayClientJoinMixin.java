package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_88014908;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_88014908.class},
   priority = 900
)
public abstract class NetHandlerPlayClientJoinMixin {
   @Inject(
      method = {"handleChunkData", "handleMapChunkBulk"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginChunk(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.CHUNK);
   }

   @Inject(
      method = {"handleChunkData", "handleMapChunkBulk"},
      at = {@At("RETURN")}
   )
   private void aetheris$endChunk(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.CHUNK);
   }

   @Inject(
      method = {"handleRespawn"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginRespawn(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.RESPAWN);
   }

   @Inject(
      method = {"handleRespawn"},
      at = {@At("RETURN")}
   )
   private void aetheris$endRespawn(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.RESPAWN);
   }

   @Inject(
      method = {"handleSpawnPlayer"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginPlayer(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.PLAYER);
   }

   @Inject(
      method = {"handleSpawnPlayer"},
      at = {@At("RETURN")}
   )
   private void aetheris$endPlayer(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.PLAYER);
   }
}
