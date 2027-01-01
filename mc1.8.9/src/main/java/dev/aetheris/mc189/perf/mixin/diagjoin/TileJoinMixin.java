package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.unmapped.C_73390696;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_73390696.class})
public abstract class TileJoinMixin {
   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginTile(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.TILE);
   }

   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDFI)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$endTile(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.TILE);
   }
}
