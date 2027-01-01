package dev.aetheris.mc1710.perf.mixin.chunklist;

import dev.aetheris.mc1710.perf.chunks.ChunkList;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_24384787.class})
public abstract class WorldRendererChunkListMixin {
   @Shadow
   private C_68333747[] f_67276190;
   @Shadow
   private int f_82103577;
   @Shadow
   private int f_04209547;
   @Unique
   private boolean aetheris$listed;

   @Shadow
   private int m_19275531(int start, int end, int layer, double tickDelta) {
      throw new AssertionError();
   }

   @Inject(
      method = {"renderChunks"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$overList(int start, int end, int layer, double tickDelta, CallbackInfoReturnable<Integer> cir) {
      C_68333747[] all = this.f_67276190;
      if (!ChunkList.abOff && !this.aetheris$listed && all != null && start == 0 && end == all.length) {
         C_68333747[] list = ChunkList.forLayer(all, layer);
         if (list != null) {
            this.aetheris$listed = true;
            this.f_67276190 = list;

            int drawn;
            try {
               drawn = this.m_19275531(0, list.length, layer, tickDelta);
            } finally {
               this.f_67276190 = all;
               this.aetheris$listed = false;
            }

            if (layer == 0) {
               int left = all.length - list.length;
               this.f_82103577 += left;
               this.f_04209547 += left;
            }

            cir.setReturnValue(drawn);
         }
      }
   }

   @Inject(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Ljava/util/Arrays;sort([Ljava/lang/Object;Ljava/util/Comparator;)V"
      )}
   )
   private void aetheris$sorted(C_74425583 camera, int layer, double tickDelta, CallbackInfoReturnable<Integer> cir) {
      ChunkList.markDirty();
   }

   @Inject(
      method = {"loadRenderers"},
      at = {@At("RETURN")}
   )
   private void aetheris$reloaded(CallbackInfo ci) {
      ChunkList.markDirty();
   }
}
