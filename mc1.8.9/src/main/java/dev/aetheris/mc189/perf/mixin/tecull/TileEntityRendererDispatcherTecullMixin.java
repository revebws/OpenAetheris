package dev.aetheris.mc189.perf.mixin.tecull;

import dev.aetheris.mc189.perf.cull.TileCull;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_73390696.class})
public abstract class TileEntityRendererDispatcherTecullMixin {
   @Shadow
   public double f_72137092;
   @Shadow
   public double f_57748606;
   @Shadow
   public double f_48255563;

   @Inject(
      method = {"renderTileEntity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$cullTile(C_40735137 te, float partialTicks, int destroyStage, CallbackInfo ci) {
      if (destroyStage < 0 && TileCull.skip(te, this.f_72137092, this.f_57748606, this.f_48255563)) {
         ci.cancel();
      }
   }
}
