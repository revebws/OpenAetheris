package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.aetheris.mc189.features.DynamicLights;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_47540058;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(
   value = {C_42232651.class},
   priority = 1500
)
public abstract class DynamicLightsEntityMixin {
   @ModifyReturnValue(
      method = {"getBrightnessForRender"},
      at = {@At("RETURN")}
   )
   private int aetheris$movingLights(int light) {
      return (Object)this instanceof C_47540058 ? light : DynamicLights.light(light, (C_42232651)(Object)this);
   }
}
