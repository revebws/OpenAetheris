package dev.aetheris.mc189.perf.mixin.arcterrain;

import dev.aetheris.mc189.arc.ArcRenderChunk;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_68333747.class})
public abstract class RenderChunkArcMixin implements ArcRenderChunk {
   @Unique
   private final int[] aetheris$meshes = new int[4];
   @Unique
   private boolean aetheris$deleted;
   @Unique
   private int[] aetheris$built;

   @Override
   public int[] aetheris$meshes() {
      return this.aetheris$meshes;
   }

   @Override
   public boolean aetheris$deleted() {
      return this.aetheris$deleted;
   }

   @Override
   public int[] aetheris$built() {
      if (this.aetheris$built == null && ArcTerrainBridge.TRACK) {
         this.aetheris$built = new int[16];
      }

      return this.aetheris$built;
   }

   @Inject(
      method = {"setCompiledChunk"},
      at = {@At("TAIL")}
   )
   private void aetheris$arcCompiled(C_78125257 compiled, CallbackInfo ci) {
      if (ArcTerrainBridge.active()) {
         ArcTerrainBridge.onCompiledChunk((C_68333747)(Object)this, compiled);
      }
   }

   @Inject(
      method = {"stopCompileTask"},
      at = {@At("TAIL")}
   )
   private void aetheris$arcStopped(CallbackInfo ci) {
      ArcTerrainBridge.markDirty();
   }

   @Inject(
      method = {"deleteGlResources"},
      at = {@At("HEAD")}
   )
   private void aetheris$arcDelete(CallbackInfo ci) {
      this.aetheris$deleted = true;
      ArcTerrainBridge.onDelete((C_68333747)(Object)this);
   }
}
