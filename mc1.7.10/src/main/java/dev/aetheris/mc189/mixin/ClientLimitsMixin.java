package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.settings.ClientLimits;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_76792751;
import net.minecraft.unmapped.C_85740840;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Minecraft.class})
public abstract class ClientLimitsMixin {
   @Shadow
   public C_34399650 f_26407825;
   @Shadow
   public C_85740840 f_70816363;
   @Shadow
   public C_76792751 f_58088711;

   @Inject(
      method = {"getLimitFramerate"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void aetheris$frameCap(CallbackInfoReturnable<Integer> cir) {
      int base = cir.getReturnValueI();
      int menu = this.f_26407825 == null && this.f_70816363 != null ? ClientLimits.menuLimit(this.f_58088711.f_35709851) : base;
      int capped = ClientLimits.limit(menu);
      if (capped != base) {
         cir.setReturnValue(capped);
      }
   }

   @Inject(
      method = {"isFramerateLimitBelowMax"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$unfocusedLimited(CallbackInfoReturnable<Boolean> cir) {
      if (ClientLimits.unfocusedCapActive()) {
         cir.setReturnValue(true);
      }
   }
}
