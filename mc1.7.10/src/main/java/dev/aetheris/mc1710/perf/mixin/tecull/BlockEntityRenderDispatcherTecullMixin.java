package dev.aetheris.mc1710.perf.mixin.tecull;

import dev.aetheris.mc1710.perf.cull.TileCull;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_73390696.class})
public abstract class BlockEntityRenderDispatcherTecullMixin {
   @Inject(
      method = {"renderTileEntity(Lnet/minecraft/tileentity/TileEntity;F)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$cullBlockEntity(C_40735137 be, float tickDelta, CallbackInfo ci) {
      if (TileCull.skip(be)) {
         ci.cancel();
      }
   }
}
