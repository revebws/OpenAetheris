package dev.aetheris.mc189.perf.mixin.particlejob;

import dev.aetheris.mc189.perf.particle.ParticleJob;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24384787;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_24384787.class})
public abstract class RenderGlobalParticleJobMixin {
   @Shadow
   @Final
   private Minecraft f_73590604;

   @Inject(
      method = {"renderEntities"},
      at = {@At("HEAD")}
   )
   private void aetheris$startParticles(C_42232651 view, C_93187338 camera, float partialTicks, CallbackInfo ci) {
      ParticleJob.start(this.f_73590604.f_49464910, view, partialTicks);
   }
}
