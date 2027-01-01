package dev.aetheris.mc189.perf.mixin.chunkfill;

import dev.aetheris.mc189.perf.chunk.ChunkFill;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_56057114;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_14917579.class})
public abstract class ChunkChunkFillMixin {
   @Shadow
   @Final
   private C_56057114[] f_71215043;
   @Shadow
   @Final
   private int[] f_38116353;
   @Shadow
   @Final
   private int[] f_71852505;
   @Shadow
   private boolean f_12808704;
   @Shadow
   private int f_78192413;

   @Shadow
   public abstract int m_53229737();

   @Inject(
      method = {"generateHeightMap"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$heightMap(CallbackInfo ci) {
      this.f_78192413 = ChunkFill.heightMap(this.f_71215043, this.m_53229737(), this.f_71852505, this.f_38116353);
      this.f_12808704 = true;
      ci.cancel();
   }
}
