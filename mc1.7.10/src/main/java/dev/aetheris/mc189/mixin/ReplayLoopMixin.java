package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Closing;
import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_82837181;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Minecraft.class})
public abstract class ReplayLoopMixin {
   @Shadow
   private C_82837181 f_45385386;

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/Timer;updateTimer()V",
         shift = Shift.AFTER
      )}
   )
   private void aetheris$replayTimer(CallbackInfo ci) {
      if (Replay.active()) {
         Replay.afterTimer((Minecraft)(Object)this, this.f_45385386);
      }
   }

   @Inject(
      method = {"runGameLoop"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;checkWindowResize()V"
      )}
   )
   private void aetheris$exportCapture(CallbackInfo ci) {
      if (Replay.active()) {
         Replay.beforeDisplayUpdate();
      }

      Recorder.frameEnds((Minecraft)(Object)this);
   }

   @Inject(
      method = {"runTick"},
      at = {@At("HEAD")}
   )
   private void aetheris$beforePackets(CallbackInfo ci) {
      Recorder.frameStart();
   }

   @Inject(
      method = {"shutdown"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$finishVideo(CallbackInfo ci) {
      if (Closing.hold((Minecraft)(Object)this)) {
         ci.cancel();
      }
   }
}
