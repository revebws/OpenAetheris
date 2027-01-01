package dev.aetheris.mc189.perf.mixin.diagparticle;

import dev.aetheris.mc189.diag.ParticleTime;
import net.minecraft.unmapped.C_34399650;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_34399650.class},
   priority = 2000
)
public abstract class WorldClientParticleTimeMixin {
   @Inject(
      method = {"doVoidFogParticles"},
      at = {@At("HEAD")}
   )
   private void aetheris$timeFog(int x, int y, int z, CallbackInfo ci) {
      ParticleTime.fogStart();
   }

   @Inject(
      method = {"doVoidFogParticles"},
      at = {@At("RETURN")}
   )
   private void aetheris$timeFogDone(int x, int y, int z, CallbackInfo ci) {
      ParticleTime.fogEnd();
   }
}
