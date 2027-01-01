package dev.aetheris.mc189.perf.mixin.d3d11probe;

import dev.aetheris.mc189.arc.D3d11Probe;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class MinecraftD3d11ProbeMixin {
   @Inject(
      method = {"startGame"},
      at = {@At("TAIL")}
   )
   private void aetheris$probeInit(CallbackInfo ci) {
      D3d11Probe.init((Minecraft)(Object)this);
   }

   @Inject(
      method = {"updateDisplay"},
      at = {@At("HEAD")}
   )
   private void aetheris$probeFrame(CallbackInfo ci) {
      D3d11Probe.frame();
   }

   @Inject(
      method = {"toggleFullscreen"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$probeFullscreen(CallbackInfo ci) {
      if (D3d11Probe.toggleFullscreen()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"runTick"},
      at = {@At("HEAD")}
   )
   private void aetheris$probeTick(CallbackInfo ci) {
      D3d11Probe.tick();
   }

   @Inject(
      method = {"shutdownMinecraftApplet"},
      at = {@At("HEAD")}
   )
   private void aetheris$probeShutdown(CallbackInfo ci) {
      D3d11Probe.shutdown();
   }
}
