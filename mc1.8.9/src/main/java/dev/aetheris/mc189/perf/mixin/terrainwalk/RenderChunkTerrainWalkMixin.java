package dev.aetheris.mc189.perf.mixin.terrainwalk;

import dev.aetheris.mc189.perf.walk.TerrainWalk;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkTerrainWalkMixin {
   @Shadow
   public C_78125257 f_58593050;
   @Unique
   private int aetheris$walkFacesChange;

   @Inject(
      method = {"setCompiledChunk"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/renderer/chunk/RenderChunk;compiledChunk:Lnet/minecraft/client/renderer/chunk/CompiledChunk;",
         opcode = 181
      )}
   )
   private void aetheris$walkBeforePublish(C_78125257 compiledChunkIn, CallbackInfo ci) {
      this.aetheris$walkFacesChange = TerrainWalk.faceChange(this.f_58593050, compiledChunkIn);
   }

   @Inject(
      method = {"setCompiledChunk"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/client/renderer/chunk/RenderChunk;compiledChunk:Lnet/minecraft/client/renderer/chunk/CompiledChunk;",
         opcode = 181,
         shift = Shift.AFTER
      )}
   )
   private void aetheris$walkAfterPublish(C_78125257 compiledChunkIn, CallbackInfo ci) {
      if (this.aetheris$walkFacesChange != 0) {
         int kind = this.aetheris$walkFacesChange;
         this.aetheris$walkFacesChange = 0;
         TerrainWalk.changed(kind);
      }
   }

   @Inject(
      method = {"stopCompileTask"},
      at = {@At("TAIL")}
   )
   private void aetheris$walkDrop(CallbackInfo ci) {
      TerrainWalk.changed(2);
   }

   @Inject(
      method = {"setNeedsUpdate"},
      at = {@At("HEAD")}
   )
   private void aetheris$walkMarked(boolean needsUpdateIn, CallbackInfo ci) {
      if (needsUpdateIn) {
         TerrainWalk.marked((C_68333747)(Object)this);
      }
   }
}
