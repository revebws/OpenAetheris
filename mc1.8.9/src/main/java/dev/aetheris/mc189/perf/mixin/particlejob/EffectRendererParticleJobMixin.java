package dev.aetheris.mc189.perf.mixin.particlejob;

import dev.aetheris.mc189.perf.particle.ParticleJob;
import dev.aetheris.mc189.perf.particle.ParticlePack;
import java.util.List;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class EffectRendererParticleJobMixin implements ParticleJob.Layers {
   @Shadow
   private List<C_47540058>[][] f_71918941;

   @Override
   public List<C_47540058>[][] aetheris$fxLayers() {
      return this.f_71918941;
   }

   @Inject(
      method = {"renderParticles"},
      at = {@At("HEAD")}
   )
   private void aetheris$takeJob(C_42232651 view, float partialTicks, CallbackInfo ci) {
      ParticleJob.beginRender(this, view, partialTicks);
   }

   @Redirect(
      method = {"renderParticles"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;size()I"
      )}
   )
   private int aetheris$loopSize(List<?> list) {
      return !ParticleJob.active() && !ParticlePack.active() ? list.size() : 0;
   }

   @Inject(
      method = {"renderParticles"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/renderer/WorldRenderer;begin(ILnet/minecraft/client/renderer/vertex/VertexFormat;)V"
      )}
   )
   private void aetheris$fill(C_42232651 view, float partialTicks, CallbackInfo ci) {
      ParticleJob.fill();
   }

   @Inject(
      method = {"renderParticles"},
      at = {@At("RETURN")}
   )
   private void aetheris$done(C_42232651 view, float partialTicks, CallbackInfo ci) {
      ParticleJob.endRender();
   }
}
