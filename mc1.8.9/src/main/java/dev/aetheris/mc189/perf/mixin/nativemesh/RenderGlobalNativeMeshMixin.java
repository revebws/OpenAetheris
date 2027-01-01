package dev.aetheris.mc189.perf.mixin.nativemesh;

import dev.aetheris.mc189.perf.mesh.NativeMesh;
import net.minecraft.unmapped.C_24384787;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalNativeMeshMixin {
   @Inject(
      method = {"loadRenderers"},
      at = {@At("TAIL")}
   )
   private void aetheris$nativeMeshExport(CallbackInfo ci) {
      NativeMesh.onLoadRenderers();
   }
}
