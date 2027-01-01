package dev.aetheris.mc189.perf.mixin.chunksched;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.perf.chunk.ChunkSched;
import net.minecraft.unmapped.C_17334338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_17334338.class})
public abstract class ChunkRenderDispatcherMixin {
   @ModifyExpressionValue(
      method = {"<init>"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=2"}
      )}
   )
   private static int aetheris$workerCount(int vanilla) {
      return ChunkSched.WORKERS;
   }

   @ModifyExpressionValue(
      method = {"<init>"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=5"}
      )}
   )
   private static int aetheris$bufferSets(int vanilla) {
      return ChunkSched.BUILDERS;
   }

   @ModifyExpressionValue(
      method = {"stopChunkUpdates"},
      at = {@At(
         value = "CONSTANT",
         args = {"intValue=5"}
      )}
   )
   private static int aetheris$bufferSetsOnStop(int vanilla) {
      return ChunkSched.BUILDERS;
   }

   @Inject(
      method = {"stopChunkUpdates"},
      at = {@At("HEAD")}
   )
   private void aetheris$clearUrgent(CallbackInfo ci) {
      ChunkSched.clearUrgent();
   }
}
