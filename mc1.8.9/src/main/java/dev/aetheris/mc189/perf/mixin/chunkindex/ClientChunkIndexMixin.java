package dev.aetheris.mc189.perf.mixin.chunkindex;

import dev.aetheris.mc189.bench.ChunkIndexProbe;
import dev.aetheris.mc189.perf.chunk.ChunkIndex;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_30731159;
import net.minecraft.unmapped.C_68899226;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(
   value = {C_30731159.class},
   priority = 900
)
public abstract class ClientChunkIndexMixin {
   @Unique
   private final ChunkIndex<C_14917579> aetheris$index = new ChunkIndex<>();

   @Redirect(
      method = {"loadChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/LongHashMap;add(JLjava/lang/Object;)V"
      )}
   )
   private void aetheris$publish(C_68899226<C_14917579> map, long key, Object value) {
      this.aetheris$index.invalidate(key);
      C_14917579 chunk = (C_14917579)value;
      map.m_33032365(key, chunk);
      this.aetheris$index.publish(key, chunk);
   }

   @Redirect(
      method = {"unloadChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/LongHashMap;remove(J)Ljava/lang/Object;"
      )}
   )
   private Object aetheris$remove(C_68899226<C_14917579> map, long key) {
      this.aetheris$index.invalidate(key);
      return map.m_47859253(key);
   }

   @Redirect(
      method = {"provideChunk(II)Lnet/minecraft/world/chunk/Chunk;"},
      require = 0,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/LongHashMap;getValueByKey(J)Ljava/lang/Object;"
      )}
   )
   private Object aetheris$lookup(C_68899226<C_14917579> map, long key) {
      if (!ChunkIndexProbe.enabled()) {
         return map.m_92517267(key);
      } else {
         ChunkIndex.Entry<C_14917579> entry = this.aetheris$index.find(key);
         if (entry == null) {
            C_14917579 chunk = map.m_92517267(key);
            if (ChunkIndexProbe.CHECK) {
               ChunkIndexProbe.misses.increment();
               if (chunk != null) {
                  ChunkIndexProbe.loadedMisses.increment();
               }
            }

            return chunk;
         } else if (ChunkIndexProbe.CHECK) {
            C_14917579 original = map.m_92517267(key);
            if (this.aetheris$index.find(key) == entry) {
               ChunkIndexProbe.hits.increment();
               if (original != entry.value()) {
                  ChunkIndexProbe.errors.increment();
               }
            }

            return original;
         } else {
            if (ChunkIndexProbe.AB) {
               ChunkIndexProbe.hit();
            }

            return entry.value();
         }
      }
   }
}
