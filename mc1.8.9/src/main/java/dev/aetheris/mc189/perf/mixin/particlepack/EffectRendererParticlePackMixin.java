package dev.aetheris.mc189.perf.mixin.particlepack;

import dev.aetheris.mc189.perf.particle.ParticlePack;
import dev.aetheris.mc189.perf.particle.ParticleTouch;
import java.util.List;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class EffectRendererParticlePackMixin {
   @Shadow
   private void m_25111871(C_47540058 fx) {
      throw new AssertionError();
   }

   @Inject(
      method = {"updateEffects"},
      at = {@At("HEAD")}
   )
   private void aetheris$packTicking(CallbackInfo ci) {
      ParticlePack.ticking();
   }

   @Inject(
      method = {"updateEffects"},
      at = {@At("RETURN")}
   )
   private void aetheris$packAllTicked(CallbackInfo ci) {
      ParticlePack.allTicked();
   }

   @Inject(
      method = {"updateEffectAlphaLayer"},
      at = {@At("HEAD")}
   )
   private void aetheris$packTickingList(List<C_47540058> list, CallbackInfo ci) {
      ParticlePack.tickingList((C_16190149)(Object)this, list);
      ParticleTouch.begin(list);
   }

   @Redirect(
      method = {"updateEffectAlphaLayer"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/particle/EffectRenderer;tickParticle(Lnet/minecraft/client/particle/EntityFX;)V"
      )}
   )
   private void aetheris$packTicked(C_16190149 self, C_47540058 fx) {
      ParticleTouch.one();
      this.m_25111871(fx);
      if (!fx.f_42219270) {
         ParticlePack.ticked(fx);
      }
   }

   @Inject(
      method = {"updateEffectAlphaLayer"},
      at = {@At("RETURN")}
   )
   private void aetheris$packListTicked(List<C_47540058> list, CallbackInfo ci) {
      ParticlePack.listTicked();
      ParticleTouch.end();
   }

   @Inject(
      method = {"clearEffects"},
      at = {@At("HEAD")}
   )
   private void aetheris$packClear(C_64041439 world, CallbackInfo ci) {
      ParticlePack.clear();
   }

   @Inject(
      method = {"renderParticles"},
      at = {@At("HEAD")}
   )
   private void aetheris$packBegin(C_42232651 view, float partialTicks, CallbackInfo ci) {
      ParticlePack.beginRender();
   }

   @Inject(
      method = {"renderParticles"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/renderer/WorldRenderer;begin(ILnet/minecraft/client/renderer/vertex/VertexFormat;)V"
      )}
   )
   private void aetheris$packFill(C_42232651 view, float partialTicks, CallbackInfo ci) {
      ParticlePack.fill((C_16190149)(Object)this, view, partialTicks);
   }

   @Inject(
      method = {"renderParticles"},
      at = {@At("RETURN")}
   )
   private void aetheris$packEnd(C_42232651 view, float partialTicks, CallbackInfo ci) {
      ParticlePack.endRender();
   }
}
