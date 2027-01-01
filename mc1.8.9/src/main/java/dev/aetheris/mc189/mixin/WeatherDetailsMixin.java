package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.core.AetherisCore;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class WeatherDetailsMixin {
   @Inject(
      method = {"renderRainSnow"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$weather(float partialTicks, CallbackInfo ci) {
      AetherisCore core = AetherisCore.get();
      if (core != null && !core.modules.video.weather.get()) {
         ci.cancel();
      }
   }

   @ModifyExpressionValue(
      method = {"renderRainSnow", "addRainParticles"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/biome/BiomeGenBase;canRain()Z"
      )}
   )
   private boolean aetheris$everywhere(boolean canRain) {
      return Features.AMBIENCE.falls() || canRain;
   }

   @ModifyExpressionValue(
      method = {"renderRainSnow"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/biome/WorldChunkManager;getTemperatureAtHeight(FI)F"
      )}
   )
   private float aetheris$rainOrSnow(float temperature) {
      return Features.AMBIENCE.falls() ? Features.AMBIENCE.temperature() : temperature;
   }

   @ModifyExpressionValue(
      method = {"addRainParticles"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/biome/BiomeGenBase;getFloatTemperature(Lnet/minecraft/util/BlockPos;)F"
      )}
   )
   private float aetheris$splashes(float temperature) {
      return Features.AMBIENCE.falls() ? Features.AMBIENCE.temperature() : temperature;
   }

   @ModifyExpressionValue(
      method = {"renderWorldPass"},
      at = {@At(
         value = "CONSTANT",
         args = {"doubleValue=128.0"}
      )}
   )
   private double aetheris$cloudOrder(double vanilla) {
      AetherisCore core = AetherisCore.get();
      return core == null ? vanilla : core.modules.video.cloudHeight.get();
   }
}
