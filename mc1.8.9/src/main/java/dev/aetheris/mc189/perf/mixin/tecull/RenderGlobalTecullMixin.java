package dev.aetheris.mc189.perf.mixin.tecull;

import dev.aetheris.mc189.perf.cull.TileCull;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalTecullMixin {
   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginTileCull(C_42232651 viewEntity, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      TileCull.begin(camera);
   }

   @Inject(
      method = {"renderEntities"},
      at = {@At("RETURN")}
   )
   private void aetheris$endTileCull(C_42232651 viewEntity, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      TileCull.end();
   }
}
