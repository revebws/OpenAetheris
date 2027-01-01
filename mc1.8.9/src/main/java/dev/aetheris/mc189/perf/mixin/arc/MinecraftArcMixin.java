package dev.aetheris.mc189.perf.mixin.arc;

import dev.aetheris.mc189.arc.ArcBridge;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftArcMixin {
   @Inject(
      method = {"startGame"},
      at = {@At("TAIL")}
   )
   private void aetheris$arcInit(CallbackInfo ci) {
      ArcBridge.init((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At("HEAD")}
   )
   private void aetheris$arcBeginFrame(CallbackInfo ci) {
      ArcBridge.beginFrame();
   }

   @Inject(
      method = {"updateDisplay"},
      at = {@At("HEAD")}
   )
   private void aetheris$arcEndFrame(CallbackInfo ci) {
      ArcBridge.endFrame();
   }

   @Inject(
      method = {"shutdownMinecraftApplet"},
      at = {@At("HEAD")}
   )
   private void aetheris$arcShutdown(CallbackInfo ci) {
      ArcBridge.shutdown();
   }
}
