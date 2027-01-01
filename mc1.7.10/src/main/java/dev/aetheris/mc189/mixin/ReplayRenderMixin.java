package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Recorder;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_03140863.class},
   priority = 1100
)
public abstract class ReplayRenderMixin {
   @Shadow
   private Minecraft f_61271335;

   @Inject(
      method = {"renderWorld"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordFrame(float partialTicks, long finishTimeNano, CallbackInfo ci) {
      if (Replay.active()) {
         Replay.beforeRenderWorld();
      } else if (Recorder.isWriting()) {
         Recorder.frame(this.f_61271335, partialTicks);
      }
   }

   @Inject(
      method = {"getFOVModifier"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void aetheris$replayFov(float partialTicks, boolean useFovSetting, CallbackInfoReturnable<Float> cir) {
      if (useFovSetting && Replay.active()) {
         cir.setReturnValue(Replay.fov(cir.getReturnValueF()));
      }
   }
}
