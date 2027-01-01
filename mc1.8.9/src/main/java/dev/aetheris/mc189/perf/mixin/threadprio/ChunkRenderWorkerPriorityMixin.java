package dev.aetheris.mc189.perf.mixin.threadprio;

import dev.aetheris.mc189.arc.FramePriority;
import net.minecraft.unmapped.C_94152763;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_94152763.class})
public abstract class ChunkRenderWorkerPriorityMixin {
   @Inject(
      method = {"run"},
      at = {@At("HEAD")}
   )
   private void aetheris$priority(CallbackInfo ci) {
      FramePriority.chunkWorker();
   }
}
