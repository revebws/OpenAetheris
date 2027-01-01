package dev.aetheris.mc1710.perf.mixin.tecull;

import dev.aetheris.mc1710.perf.cull.TileCull;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_74425583;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class WorldRendererTecullMixin {
   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginTileCull(C_74425583 camera, C_93187338 culler, float tickDelta, CallbackInfo ci) {
      TileCull.begin(culler);
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$endTileCull(C_74425583 camera, C_93187338 culler, float tickDelta, CallbackInfo ci) {
      TileCull.end();
   }
}
