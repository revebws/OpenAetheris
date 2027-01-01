package dev.aetheris.mc189.mixin;

import dev.aetheris.mc1710.mixin.ParticleEmitterAccessor;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_60676429;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.util.EnumParticleTypes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class HitParticlesMixin {
   @Shadow
   protected C_64041439 f_79662056;
   @Unique
   private boolean aetheris$adding;

   @Shadow
   public abstract void m_20116138(C_47540058 var1);

   @Inject(
      method = {"addEffect"},
      at = {@At("TAIL")}
   )
   private void aetheris$moreParticles(C_47540058 particle, CallbackInfo ci) {
      if (!this.aetheris$adding && particle instanceof C_60676429) {
         ParticleEmitterAccessor emitter = (ParticleEmitterAccessor)particle;
         String type = emitter.aetheris$type();
         this.aetheris$adding = true;

         try {
            for (int i = Features.HIT_PARTICLES.extra("magicCrit".equals(type) ? EnumParticleTypes.CRIT_MAGIC : EnumParticleTypes.CRIT); i > 0; i--) {
               this.m_20116138(new C_60676429(this.f_79662056, emitter.aetheris$on(), type));
            }
         } finally {
            this.aetheris$adding = false;
         }
      }
   }
}
