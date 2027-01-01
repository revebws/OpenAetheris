package dev.aetheris.mc189.perf.mixin.chunkfill;

import dev.aetheris.mc189.perf.chunk.ChunkFill;
import net.minecraft.unmapped.C_56057114;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_56057114.class})
public abstract class ExtendedBlockStorageChunkFillMixin {
   @Shadow
   private int f_06127578;
   @Shadow
   private int f_16215378;
   @Shadow
   private char[] f_45038937;

   @Inject(
      method = {"removeInvalidBlocks"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$counts(CallbackInfo ci) {
      long r = ChunkFill.counts(this.f_45038937);
      this.f_06127578 = (int)r;
      this.f_16215378 = (int)(r >>> 32);
      ci.cancel();
   }
}
