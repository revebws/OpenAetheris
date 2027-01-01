package dev.aetheris.mc189.perf.mixin.tilekeep;

import dev.aetheris.mc189.arc.TileKeep;
import net.minecraft.unmapped.C_44755940;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_44755940.class})
public abstract class TileEntitySkullTileKeepMixin {
   @Inject(
      method = {"readFromNBT", "setType", "setPlayerProfile", "setSkullRotation"},
      at = {@At("RETURN")}
   )
   private void aetheris$headChanged(CallbackInfo ci) {
      TileKeep.changed();
   }
}
