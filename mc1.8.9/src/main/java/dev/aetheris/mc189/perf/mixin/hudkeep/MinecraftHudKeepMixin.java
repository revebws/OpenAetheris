package dev.aetheris.mc189.perf.mixin.hudkeep;

import dev.aetheris.mc189.perf.gui.HudKeep;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftHudKeepMixin {
   @Inject(
      method = {"runTick"},
      at = {@At("HEAD")}
   )
   private void aetheris$tick(CallbackInfo ci) {
      HudKeep.tickStart();
   }

   @Inject(
      method = {"runTick"},
      at = {@At("RETURN")}
   )
   private void aetheris$ticked(CallbackInfo ci) {
      HudKeep.tickEnd();
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/Util;runTask(Ljava/util/concurrent/FutureTask;Lorg/apache/logging/log4j/Logger;)Ljava/lang/Object;"
      )}
   )
   private void aetheris$task(CallbackInfo ci) {
      HudKeep.task();
   }
}
