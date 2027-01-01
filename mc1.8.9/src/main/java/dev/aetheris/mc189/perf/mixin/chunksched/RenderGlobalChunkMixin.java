package dev.aetheris.mc189.perf.mixin.chunksched;

import dev.aetheris.mc189.perf.chunk.ChunkSched;
import java.util.Set;
import net.minecraft.unmapped.C_17334338;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalChunkMixin {
   @Shadow
   private Set<C_68333747> f_84097449;

   @Redirect(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkRenderDispatcher;updateChunkNow(Lnet/minecraft/client/renderer/chunk/RenderChunk;)Z"
      )}
   )
   private boolean aetheris$buildNearAsync(C_17334338 dispatcher, C_68333747 chunk) {
      ChunkSched.takenNear(chunk);
      return ChunkSched.updateNear(dispatcher, chunk);
   }

   @Inject(
      method = {"setupTerrain"},
      at = {@At("TAIL")}
   )
   private void aetheris$unqueueNear(C_42232651 viewEntity, double partialTicks, C_93187338 camera, int frameCount, boolean playerSpectator, CallbackInfo ci) {
      ChunkSched.unqueueNear(this.f_84097449);
   }

   @ModifyArg(
      method = {"updateChunks"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkRenderDispatcher;runChunkUploads(J)Z"
      )},
      index = 0
   )
   private long aetheris$uploadBudget(long finishTimeNano) {
      return ChunkSched.uploadDeadline(finishTimeNano);
   }
}
