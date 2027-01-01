package dev.aetheris.mc1710.perf.mixin.chunklist;

import dev.aetheris.mc1710.perf.chunks.ChunkList;
import net.minecraft.unmapped.C_68333747;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkChunkListMixin {
   @Shadow
   public boolean[] f_73431419;

   @Inject(
      method = {"rebuildChunk", "stopCompileTask"},
      at = {@At("HEAD")}
   )
   private void aetheris$beforeFlags(CallbackInfo ci) {
      ChunkList.before(this.f_73431419);
   }

   @Inject(
      method = {"rebuildChunk", "stopCompileTask"},
      at = {@At("RETURN")}
   )
   private void aetheris$afterFlags(CallbackInfo ci) {
      ChunkList.after(this.f_73431419);
   }
}
