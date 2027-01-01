package dev.aetheris.mc189.perf.mixin.activechunks;

import dev.aetheris.mc189.perf.chunk.ActiveChunksHolder;
import dev.aetheris.mc189.perf.chunk.ClientActiveChunks;
import java.util.Collection;
import java.util.Set;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_97313606;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_34399650.class})
public abstract class WorldClientRetainMixin {
   @Unique
   private ClientActiveChunks aetheris$chunksNow() {
      return ((ActiveChunksHolder)this).aetheris$activeChunks();
   }

   @Redirect(
      method = {"updateBlocks"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Set;retainAll(Ljava/util/Collection;)Z"
      )}
   )
   private boolean aetheris$retainActive(Set<C_97313606> previous, Collection<?> active) {
      ClientActiveChunks c = this.aetheris$chunksNow();
      if (c == null) {
         return previous.retainAll(active);
      } else {
         c.retain(previous, (Set<C_97313606>)active);
         return true;
      }
   }

   @Redirect(
      method = {"updateBlocks"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Set;clear()V"
      )}
   )
   private void aetheris$clearPrevious(Set<C_97313606> previous) {
      ClientActiveChunks c = this.aetheris$chunksNow();
      if (c == null) {
         previous.clear();
      } else {
         c.clear(previous);
      }
   }

   @Redirect(
      method = {"updateBlocks"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Set;contains(Ljava/lang/Object;)Z"
      )}
   )
   private boolean aetheris$previousHas(Set<C_97313606> previous, Object chunk) {
      ClientActiveChunks c = this.aetheris$chunksNow();
      return c == null ? previous.contains(chunk) : c.contains(previous, (C_97313606)chunk);
   }

   @Redirect(
      method = {"updateBlocks"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/Set;add(Ljava/lang/Object;)Z"
      )}
   )
   private boolean aetheris$previousAdd(Set<C_97313606> previous, Object chunk) {
      ClientActiveChunks c = this.aetheris$chunksNow();
      return c == null ? previous.add((C_97313606)chunk) : c.addPrevious(previous, (C_97313606)chunk);
   }
}
