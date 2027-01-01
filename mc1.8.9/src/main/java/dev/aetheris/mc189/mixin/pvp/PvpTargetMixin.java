package dev.aetheris.mc189.mixin.pvp;

import dev.aetheris.mc189.modules.PvpModules;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class PvpTargetMixin {
   @Shadow
   @Final
   private Minecraft f_61271335;

   @Inject(
      method = {"getMouseOver"},
      at = {@At("RETURN")}
   )
   private void aetheris$lastTarget(float partialTicks, CallbackInfo ci) {
      PvpModules.observeTarget(this.f_61271335, partialTicks);
   }
}
