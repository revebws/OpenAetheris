package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.features.Ambience;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_90532916;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_64041439.class})
public abstract class AmbienceMixin {
   @Shadow
   @Final
   public C_90532916 f_00524883;

   @Inject(
      method = {"getCelestialAngle"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$time(float partialTicks, CallbackInfoReturnable<Float> cir) {
      if ((Object)this instanceof C_34399650) {
         long time = Features.AMBIENCE.time();
         if (time >= 0L) {
            cir.setReturnValue(this.f_00524883.m_49698348(time, 0.0F));
         }
      }
   }

   @Inject(
      method = {"getRainStrength"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$rain(float partialTicks, CallbackInfoReturnable<Float> cir) {
      if ((Object)this instanceof C_34399650) {
         Ambience.Weather weather = Features.AMBIENCE.weather();
         if (weather != Ambience.Weather.WORLD) {
            cir.setReturnValue(weather == Ambience.Weather.CLEAR ? 0.0F : 1.0F);
         }
      }
   }

   @Inject(
      method = {"getThunderStrength"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$noStorm(float partialTicks, CallbackInfoReturnable<Float> cir) {
      if ((Object)this instanceof C_34399650 && Features.AMBIENCE.weather() != Ambience.Weather.WORLD) {
         cir.setReturnValue(0.0F);
      }
   }

   @WrapMethod(
      method = {"calculateInitialSkylight"}
   )
   private void aetheris$worldsOwnLight(Operation<Void> original) {
      if (!((Object)this instanceof C_34399650)) {
         original.call();
      } else {
         Features.AMBIENCE.pause();

         try {
            original.call();
         } finally {
            Features.AMBIENCE.resume();
         }
      }
   }
}
