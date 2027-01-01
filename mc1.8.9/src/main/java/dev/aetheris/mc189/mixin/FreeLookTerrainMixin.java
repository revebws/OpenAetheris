package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class FreeLookTerrainMixin {
   @Inject(
      method = {"setupTerrain"},
      at = {@At("HEAD")}
   )
   private void aetheris$freeLookTerrain(C_42232651 view, double partialTicks, C_93187338 camera, int frame, boolean spectator, CallbackInfo ci) {
      Features.FREE_LOOK.begin();
   }

   @Inject(
      method = {"setupTerrain"},
      at = {@At("RETURN")}
   )
   private void aetheris$freeLookTerrainEnd(C_42232651 view, double partialTicks, C_93187338 camera, int frame, boolean spectator, CallbackInfo ci) {
      Features.FREE_LOOK.end();
   }
}
