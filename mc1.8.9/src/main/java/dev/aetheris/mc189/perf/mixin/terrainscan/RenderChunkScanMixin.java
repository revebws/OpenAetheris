package dev.aetheris.mc189.perf.mixin.terrainscan;

import dev.aetheris.mc189.perf.chunk.TerrainScan;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkScanMixin {
   @Inject(
      method = {"setNeedsUpdate"},
      at = {@At("TAIL")}
   )
   private void aetheris$marked(boolean needsUpdate, CallbackInfo ci) {
      if (needsUpdate) {
         TerrainScan.marked();
      }
   }
}
