package dev.aetheris.mc189.perf.mixin.particles;

import dev.aetheris.mc189.perf.limits.ParticleCull;
import java.util.List;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_93396801;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class EffectRendererMixin {
   @Shadow
   private List<C_47540058>[][] f_71918941;

   @Redirect(
      method = {"renderParticles"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/particle/EntityFX;renderParticle(Lnet/minecraft/client/renderer/WorldRenderer;Lnet/minecraft/entity/Entity;FFFFFF)V"
      )}
   )
   private void aetheris$renderIfVisible(
      C_47540058 fx, C_93396801 wr, C_42232651 view, float partialTicks, float rotX, float rotXZ, float rotZ, float rotYZ, float rotXY
   ) {
      if (ParticleCull.visible(fx, partialTicks, ((EntityFXAccessor)fx).aetheris$getParticleScale())) {
         fx.m_32469004(wr, view, partialTicks, rotX, rotXZ, rotZ, rotYZ, rotXY);
      }
   }

   @Inject(
      method = {"addEffect"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$capParticles(C_47540058 effect, CallbackInfo ci) {
      int max = ParticleCull.MAX_PARTICLES;
      if (max > 0) {
         int total = 0;

         for (int i = 0; i < 4; i++) {
            total += this.f_71918941[i][0].size() + this.f_71918941[i][1].size();
         }

         if (total >= max) {
            ci.cancel();
         }
      }
   }
}
