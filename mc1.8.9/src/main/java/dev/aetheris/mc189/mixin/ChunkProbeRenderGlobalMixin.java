package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.bench.ChunkLoadProbe;
import java.util.List;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class ChunkProbeRenderGlobalMixin {
   @Shadow
   private List<?> f_68578288;

   @Inject(
      method = {"setupTerrain"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/chunk/ChunkRenderDispatcher;clearChunkUpdates()V"
      )}
   )
   private void aetheris$probeWalkEnd(C_42232651 viewEntity, double partialTicks, C_93187338 camera, int frameCount, boolean playerSpectator, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.walkEnd(this.f_68578288);
      }
   }
}
