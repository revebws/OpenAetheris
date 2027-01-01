package dev.aetheris.mc189.mixin;

import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_76093612;
import net.minecraft.unmapped.C_86826670;
import net.minecraft.unmapped.C_87535732;
import net.minecraft.unmapped.C_87711245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_86826670.class})
public abstract class TradeListMixin extends C_87711245 {
   @Shadow
   private C_87535732 f_94316142;
   @Shadow
   private int f_66662420;

   private TradeListMixin(C_46053237 container) {
      super(container);
   }

   @Inject(
      method = {"drawScreen"},
      at = {@At("HEAD")}
   )
   private void aetheris$tradeIsThere(int mouseX, int mouseY, float partialTicks, CallbackInfo ci) {
      C_76093612 trades = this.f_94316142.m_10556492(this.f_78495264.f_28396371);
      if (trades != null && !trades.isEmpty()) {
         this.f_66662420 = Math.max(0, Math.min(this.f_66662420, trades.size() - 1));
      }
   }
}
