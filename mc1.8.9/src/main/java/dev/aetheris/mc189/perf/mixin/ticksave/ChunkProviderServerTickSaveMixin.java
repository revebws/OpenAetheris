package dev.aetheris.mc189.perf.mixin.ticksave;

import dev.aetheris.mc189.perf.chunk.TickSave;
import net.minecraft.unmapped.C_27018031;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_27018031.class})
public abstract class ChunkProviderServerTickSaveMixin {
   @Inject(
      method = {"unloadQueuedChunks", "saveChunks"},
      at = {@At("HEAD")}
   )
   private void aetheris$saveBegin(CallbackInfoReturnable<Boolean> cir) {
      TickSave.begin();
   }

   @Inject(
      method = {"unloadQueuedChunks", "saveChunks"},
      at = {@At("RETURN")}
   )
   private void aetheris$saveEnd(CallbackInfoReturnable<Boolean> cir) {
      TickSave.end();
   }
}
