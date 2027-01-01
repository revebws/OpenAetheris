package dev.aetheris.mc189.perf.mixin.entcull;

import dev.aetheris.mc189.arc.TileKeep;
import dev.aetheris.mc189.perf.cull.CullFlag;
import dev.aetheris.mc189.perf.cull.EntityCuller;
import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_73390696.class})
public abstract class TileEntityRendererDispatcherMixin {
   @Inject(
      method = {"renderTileEntity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$cullOccluded(C_40735137 te, float partialTicks, int destroyStage, CallbackInfo ci) {
      if (destroyStage < 0 && EntityCuller.active && ((CullFlag)te).aetheris$isOccluded() && !TileKeep.taken(te) && !Shaders.shadowDrawing()) {
         ci.cancel();
      }
   }
}
