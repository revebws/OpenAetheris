package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import java.util.List;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53395757;
import net.minecraft.unmapped.C_60676429;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class HitParticlesMixin {
   @Shadow
   protected C_64041439 f_79662056;
   @Shadow
   private List<C_60676429> f_67293148;

   @Inject(
      method = {"emitParticleAtEntity"},
      at = {@At("TAIL")}
   )
   private void aetheris$moreParticles(C_42232651 entity, C_53395757 type, CallbackInfo ci) {
      for (int i = Features.HIT_PARTICLES.extra(type); i > 0; i--) {
         this.f_67293148.add(new C_60676429(this.f_79662056, entity, type));
      }
   }
}
