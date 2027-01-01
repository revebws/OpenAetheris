package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatRecorder;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_73390696.class})
public abstract class TileEntityRendererDispatcherCompatMixin {
   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$enter(CallbackInfo ci) {
      CompatRecorder.push(10);
   }

   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$leave(CallbackInfo ci) {
      CompatRecorder.pop();
   }
}
