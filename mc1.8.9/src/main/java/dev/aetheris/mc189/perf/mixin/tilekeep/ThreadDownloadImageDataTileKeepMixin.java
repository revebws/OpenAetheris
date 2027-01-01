package dev.aetheris.mc189.perf.mixin.tilekeep;

import dev.aetheris.mc189.arc.TileKeep;
import net.minecraft.unmapped.C_63022874;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_63022874.class})
public abstract class ThreadDownloadImageDataTileKeepMixin {
   @Inject(
      method = {"setBufferedImage"},
      at = {@At("RETURN")}
   )
   private void aetheris$skinArrived(CallbackInfo ci) {
      TileKeep.changed();
   }
}
