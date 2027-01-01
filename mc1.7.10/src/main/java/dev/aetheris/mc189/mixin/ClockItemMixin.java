package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_43134216;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({C_43134216.class})
public abstract class ClockItemMixin {
   @WrapMethod(
      method = {"updateAnimation"}
   )
   private void aetheris$serversTime(Operation<Void> original) {
      Features.AMBIENCE.pause();

      try {
         original.call();
      } finally {
         Features.AMBIENCE.resume();
      }
   }
}
