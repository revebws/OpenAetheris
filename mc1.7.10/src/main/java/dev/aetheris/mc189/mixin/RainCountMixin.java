package dev.aetheris.mc189.mixin;

import dev.aetheris.net.ServerNumbers;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_03140863.class})
public abstract class RainCountMixin {
   @ModifyVariable(
      method = {"addRainParticles"},
      at = {@At("STORE")},
      ordinal = 0
   )
   private float aetheris$splashes(float strength) {
      return ServerNumbers.splashes(strength);
   }
}
