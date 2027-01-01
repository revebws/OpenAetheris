package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.features.Features;
import net.minecraft.unmapped.C_70699216;
import org.spongepowered.asm.mixin.Mixin;

@Mixin({C_70699216.class})
public abstract class CreativeSearchMixin {
   @WrapMethod(
      method = {"updateCreativeSearch"}
   )
   private void aetheris$gamesOwnTooltips(Operation<Void> original) {
      if (!Features.TOOLTIPS.beginSearch()) {
         original.call();
      } else {
         try {
            original.call();
         } finally {
            Features.TOOLTIPS.endSearch();
         }
      }
   }
}
