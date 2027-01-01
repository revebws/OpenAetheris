package dev.aetheris.mc189.perf.mixin.diagjoin;

import dev.aetheris.mc189.arc.JoinTrace;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {Minecraft.class},
   priority = 900
)
public abstract class MinecraftJoinMixin {
   @Inject(
      method = {"runGameLoop"},
      at = {@At("HEAD")}
   )
   private void aetheris$traceLoop(CallbackInfo ci) {
      JoinTrace.loop();
   }

   @Inject(
      method = {"loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"},
      at = {@At("HEAD")}
   )
   private void aetheris$traceWorld(C_34399650 world, String message, CallbackInfo ci) {
      if (world != null) {
         JoinTrace.start();
         JoinTrace.begin(JoinTrace.Phase.WORLD);
      }
   }

   @Inject(
      method = {"loadWorld(Lnet/minecraft/client/multiplayer/WorldClient;Ljava/lang/String;)V"},
      at = {@At("RETURN")}
   )
   private void aetheris$traceWorldEnd(C_34399650 world, String message, CallbackInfo ci) {
      if (world != null) {
         JoinTrace.end(JoinTrace.Phase.WORLD);
      }
   }

   @Inject(
      method = {"runTick"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginTick(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.TICK);
   }

   @Inject(
      method = {"runTick"},
      at = {@At("RETURN")}
   )
   private void aetheris$endTick(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.TICK);
   }

   @Inject(
      method = {"updateDisplay"},
      at = {@At("HEAD")}
   )
   private void aetheris$beginDisplay(CallbackInfo ci) {
      JoinTrace.begin(JoinTrace.Phase.DISPLAY);
   }

   @Inject(
      method = {"updateDisplay"},
      at = {@At("RETURN")}
   )
   private void aetheris$endDisplay(CallbackInfo ci) {
      JoinTrace.end(JoinTrace.Phase.DISPLAY);
   }
}
