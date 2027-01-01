package dev.aetheris.mc189.perf.mixin.nativemesh;

import dev.aetheris.mc189.perf.mesh.NativeMesh;
import net.minecraft.unmapped.C_14917579;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_14917579.class})
public abstract class ChunkNativeMeshDebugMixin {
   @Inject(
      method = {"fillChunk"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/lang/System;arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V",
         ordinal = 2
      )}
   )
   private void aetheris$beforeBiomes(byte[] data, int mask, boolean whole, CallbackInfo ci) {
      if (NativeMesh.DEBUG_BIOME_DELAY_MS > 0L && whole) {
         try {
            Thread.sleep(NativeMesh.DEBUG_BIOME_DELAY_MS);
         } catch (InterruptedException var6) {
            Thread.currentThread().interrupt();
         }
      }
   }
}
