package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.shaders.Shaders;
import net.minecraft.unmapped.C_42182049;
import net.minecraft.unmapped.C_92307791;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_42182049.class})
public abstract class ShadersBeaconMixin {
   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$beaconBegin(C_92307791 te, double x, double y, double z, float partialTicks, int destroyStage, CallbackInfo ci) {
      Shaders.beacon(true);
   }

   @Inject(
      method = {"renderTileEntityAt(Lnet/minecraft/tileentity/TileEntityBeacon;DDDFI)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$beaconEnd(C_92307791 te, double x, double y, double z, float partialTicks, int destroyStage, CallbackInfo ci) {
      Shaders.beacon(false);
   }
}
