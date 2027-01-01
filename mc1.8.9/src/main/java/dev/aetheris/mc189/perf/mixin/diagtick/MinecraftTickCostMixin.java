package dev.aetheris.mc189.perf.mixin.diagtick;

import dev.aetheris.mc189.diag.TickCost;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Minecraft.class},
   priority = 1900
)
public abstract class MinecraftTickCostMixin {
   @Inject(
      method = {"runTick"},
      at = {@At("HEAD")}
   )
   private void aetheris$tickCostStart(CallbackInfo ci) {
      TickCost.tickStart();
   }

   @Inject(
      method = {"runTick"},
      at = {@At("TAIL")}
   )
   private void aetheris$tickCostEnd(CallbackInfo ci) {
      TickCost.tickEnd();
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At("RETURN")}
   )
   private void aetheris$tickCostFrameEnd(CallbackInfo ci) {
      TickCost.frameEnd();
   }
}
