package dev.aetheris.mc189.perf.mixin.deadparticles;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.perf.particle.DeadParticles;
import java.util.Collection;
import java.util.List;
import net.minecraft.unmapped.C_16190149;
import net.minecraft.unmapped.C_47540058;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16190149.class})
public abstract class EffectRendererDeadParticlesMixin {
   @Inject(
      method = {"addEffect"},
      at = {@At("HEAD")}
   )
   private void aetheris$added(C_47540058 fx, CallbackInfo ci) {
      DeadParticles.added(fx);
   }

   @WrapOperation(
      method = {"updateEffectAlphaLayer"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;removeAll(Ljava/util/Collection;)Z"
      )}
   )
   private boolean aetheris$removeDead(List<C_47540058> layer, Collection<?> dead, Operation<Boolean> original) {
      return DeadParticles.remove(layer, dead);
   }
}
