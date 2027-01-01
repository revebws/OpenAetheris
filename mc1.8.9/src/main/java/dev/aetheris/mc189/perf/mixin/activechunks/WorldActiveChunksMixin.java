package dev.aetheris.mc189.perf.mixin.activechunks;

import dev.aetheris.mc189.perf.chunk.ActiveChunksHolder;
import dev.aetheris.mc189.perf.chunk.ClientActiveChunks;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_97313606;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_64041439.class})
public abstract class WorldActiveChunksMixin implements ActiveChunksHolder {
   @Shadow
   protected Set<C_97313606> f_37425664;
   @Unique
   private ClientActiveChunks aetheris$chunks;
   @Unique
   private boolean aetheris$compare;

   @Shadow
   protected abstract int m_48407709();

   @Override
   public ClientActiveChunks aetheris$activeChunks() {
      return this.aetheris$chunks;
   }

   @Redirect(
      method = {"setActivePlayerChunksAndCheckLight"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;size()I",
         ordinal = 0
      )}
   )
   private int aetheris$buildActiveChunks(List<C_40996800> players) {
      int n = players.size();
      if (n >= 2
         && !this.aetheris$compare
         && C_34399650.class.equals(this.getClass())
         && this.f_37425664.getClass() == HashSet.class
         && ClientActiveChunks.enabled()) {
         int radius = this.m_48407709();
         if (radius >= 1 && radius <= 64) {
            if (this.aetheris$chunks == null) {
               this.aetheris$chunks = new ClientActiveChunks();
            }

            this.aetheris$chunks.build(players, radius, this.f_37425664);
            if (ClientActiveChunks.CHECK) {
               this.aetheris$compare = true;
               return n;
            } else {
               return 0;
            }
         } else {
            return n;
         }
      } else {
         return n;
      }
   }

   @Inject(
      method = {"setActivePlayerChunksAndCheckLight"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/profiler/Profiler;endSection()V",
         ordinal = 0
      )}
   )
   private void aetheris$checkActiveChunks(CallbackInfo ci) {
      if (ClientActiveChunks.CHECK && this.aetheris$compare) {
         this.aetheris$compare = false;
         this.aetheris$chunks.verify(this.f_37425664);
      }
   }
}
