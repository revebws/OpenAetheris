package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.features.Features;
import java.util.List;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_88708284;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_88708284.class})
public abstract class TooltipDurabilityMixin {
   @Inject(
      method = {"getTooltip"},
      at = {@At("RETURN")}
   )
   private void aetheris$durability(C_40996800 player, boolean advanced, CallbackInfoReturnable<List<String>> cir) {
      C_88708284 stack = (C_88708284)(Object)this;
      List<String> lines = cir.getReturnValue();
      Features.TOOLTIPS.add(stack, advanced, lines);
      String food = Features.TOOLTIPS.isSearching() ? null : Features.HUNGER_BAR.tooltipLine(stack);
      if (food != null) {
         lines.add(food);
      }

      Features.TOOLTIPS.addMap(stack, lines);
   }
}
