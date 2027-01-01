package dev.aetheris.mc189.perf.mixin.terrainscan;

import dev.aetheris.mc189.perf.chunk.TerrainScan;
import dev.aetheris.mc189.perf.walk.TerrainWalk;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalScanMixin {
   @Shadow
   private List<?> f_68578288;
   @Shadow
   private Set<C_68333747> f_84097449;
   @Unique
   private List<?> aetheris$walked;
   @Unique
   private boolean aetheris$skipWalk;
   @Unique
   private long aetheris$scanStart;

   @Inject(
      method = {"setupTerrain"},
      at = {@At("TAIL")}
   )
   private void aetheris$scanned(C_42232651 viewEntity, double partialTicks, C_93187338 camera, int frameCount, boolean playerSpectator, CallbackInfo ci) {
      if (this.aetheris$scanStart != 0L) {
         TerrainWalk.listCost(true, this.aetheris$scanStart);
         this.aetheris$scanStart = 0L;
      }
   }

   @Inject(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkRenderDispatcher;clearChunkUpdates()V"
      )}
   )
   private void aetheris$decideWalk(C_42232651 viewEntity, double partialTicks, C_93187338 camera, int frameCount, boolean playerSpectator, CallbackInfo ci) {
      boolean walk = TerrainScan.mustWalk(this.f_84097449.isEmpty(), this.f_68578288 == this.aetheris$walked);
      this.aetheris$scanStart = TerrainWalk.COUNT && walk && this.f_68578288 != this.aetheris$walked ? System.nanoTime() : 0L;
      this.aetheris$skipWalk = !walk;
      this.aetheris$walked = this.f_68578288;
   }

   @Redirect(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;iterator()Ljava/util/Iterator;"
      )}
   )
   private Iterator<?> aetheris$walk(List<?> list) {
      return this.aetheris$skipWalk ? Collections.emptyIterator() : list.iterator();
   }
}
