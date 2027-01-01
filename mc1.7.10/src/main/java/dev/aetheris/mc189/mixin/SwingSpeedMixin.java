package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_74425583.class})
public abstract class SwingSpeedMixin {
   @Inject(
      method = {"getArmSwingAnimationEnd"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void aetheris$swingSpeed(CallbackInfoReturnable<Integer> cir) {
      if ((Object)this == Minecraft.m_20213497().f_28396371) {
         int ticks = Features.ITEM_SIZE.swingTicks(cir.getReturnValueI());
         if (ticks != cir.getReturnValueI()) {
            cir.setReturnValue(ticks);
         }
      }
   }
}
