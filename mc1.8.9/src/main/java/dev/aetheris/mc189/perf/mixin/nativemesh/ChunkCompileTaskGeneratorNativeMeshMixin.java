package dev.aetheris.mc189.perf.mixin.nativemesh;

import dev.aetheris.mc189.perf.mesh.NativeMesh;
import dev.aetheris.mc189.perf.mesh.NativeMeshHooks;
import net.minecraft.unmapped.C_10443251;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({C_10443251.class})
public abstract class ChunkCompileTaskGeneratorNativeMeshMixin implements NativeMeshHooks.Task {
   @Unique
   private NativeMesh.Worker aetheris$nativeMesh;

   @Override
   public NativeMesh.Worker aetheris$nativeMesh() {
      return this.aetheris$nativeMesh;
   }

   @Override
   public void aetheris$setNativeMesh(NativeMesh.Worker worker) {
      this.aetheris$nativeMesh = worker;
   }
}
