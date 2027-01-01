package dev.aetheris.mc189.mixin;

import dev.aetheris.net.ServerNumbers;
import net.minecraft.unmapped.C_81721916;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({C_81721916.class})
public abstract class FlySpeedMixin {
   @ModifyVariable(
      method = {"setFlySpeed"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private float aetheris$speed(float speed) {
      return ServerNumbers.flySpeed(speed);
   }
}
