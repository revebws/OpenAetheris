package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.bench.ChunkLoadProbe;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class ChunkProbeEntityRendererMixin {
   private static final String SETUP = "Lnet/minecraft/client/renderer/RenderGlobal;setupTerrain(Lnet/minecraft/entity/Entity;DLnet/minecraft/client/renderer/culling/ICamera;IZ)V";
   private static final String UPDATE = "Lnet/minecraft/client/renderer/RenderGlobal;updateChunks(J)V";

   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;setupTerrain(Lnet/minecraft/entity/Entity;DLnet/minecraft/client/renderer/culling/ICamera;IZ)V"
      )}
   )
   private void aetheris$setupStart(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.setupStart();
      }
   }

   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;setupTerrain(Lnet/minecraft/entity/Entity;DLnet/minecraft/client/renderer/culling/ICamera;IZ)V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$setupEnd(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.setupEnd();
      }
   }

   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;updateChunks(J)V"
      )}
   )
   private void aetheris$updateStart(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.updateStart(finishTimeNano);
      }
   }

   @Inject(
      method = {"renderWorldPass"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;updateChunks(J)V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$updateEnd(int pass, float partialTicks, long finishTimeNano, CallbackInfo ci) {
      if (ChunkLoadProbe.ON) {
         ChunkLoadProbe.updateEnd();
      }
   }
}
