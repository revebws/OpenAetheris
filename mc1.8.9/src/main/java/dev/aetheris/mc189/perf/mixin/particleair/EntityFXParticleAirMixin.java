package dev.aetheris.mc189.perf.mixin.particleair;

import dev.aetheris.mc189.perf.particle.ParticleAir;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({C_47540058.class})
public abstract class EntityFXParticleAirMixin extends C_42232651 {
   private EntityFXParticleAirMixin(C_64041439 world) {
      super(world);
   }

   @Override
   public void m_15512507(double x, double y, double z) {
      C_47540058 self = (C_47540058)(Object)this;
      if (!this.f_75651799 && ParticleAir.move(self, x, y, z)) {
         if (ParticleAir.checking()) {
            ParticleAir.takeBack(self);
            super.m_15512507(x, y, z);
            ParticleAir.compare(self);
         }
      } else {
         super.m_15512507(x, y, z);
      }
   }
}
