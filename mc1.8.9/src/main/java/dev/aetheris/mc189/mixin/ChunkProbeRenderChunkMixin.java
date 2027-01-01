package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.bench.ChunkLoadProbe;
import net.minecraft.unmapped.C_10443251;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class ChunkProbeRenderChunkMixin {
   @Inject(
      method = {"setCompiledChunk"},
      at = {@At("HEAD")}
   )
   private void aetheris$published(C_78125257 compiled, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.sectionPublished(((C_68333747)(Object)this).m_06437328(), compiled);
      }
   }

   @Inject(
      method = {"rebuildChunk"},
      at = {@At("HEAD")}
   )
   private void aetheris$buildStart(float x, float y, float z, C_10443251 task, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.buildStart();
      }
   }

   @Inject(
      method = {"rebuildChunk"},
      at = {@At("RETURN")}
   )
   private void aetheris$buildEnd(float x, float y, float z, C_10443251 task, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.buildEnd(task.m_05527801());
      }
   }
}
