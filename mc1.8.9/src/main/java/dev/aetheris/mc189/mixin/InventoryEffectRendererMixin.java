package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.AetherisClient;
import net.minecraft.unmapped.C_20139014;
import net.minecraft.unmapped.C_46053237;
import net.minecraft.unmapped.C_87711245;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_20139014.class})
public abstract class InventoryEffectRendererMixin extends C_87711245 {
   @Unique
   private static final int aetheris$LIST = 126;

   private InventoryEffectRendererMixin(C_46053237 container) {
      super(container);
   }

   @Inject(
      method = {"updateActivePotionEffects"},
      at = {@At("TAIL")}
   )
   private void aetheris$keepCentred(CallbackInfo ci) {
      if (AetherisClient.core() != null && AetherisClient.core().modules.client.centredInventory.get()) {
         this.f_86721753 = Math.max((this.f_05230747 - this.f_99871233) / 2, Math.min(Math.min(this.f_86721753, 126), this.f_05230747 - this.f_99871233));
      }
   }
}
