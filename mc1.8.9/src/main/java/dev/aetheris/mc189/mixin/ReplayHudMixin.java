package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplayClock;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class ReplayHudMixin {
   @Shadow
   private long f_54909530;

   @WrapOperation(
      method = {"renderPlayerStats"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;getSystemTime()J"
      )}
   )
   private long aetheris$replayHeartTime(Operation<Long> original) {
      long now = Replay.active() ? ReplayClock.millis() : original.call();
      if (now < this.f_54909530) {
         this.f_54909530 = 0L;
      }

      return now;
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$replayHideHud(float partialTicks, CallbackInfo ci) {
      if (Replay.hideHud()) {
         Minecraft.m_20213497().f_19113424.m_21822970();
         ci.cancel();
      }
   }

   @ModifyExpressionValue(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/settings/KeyBinding;isKeyDown()Z"
      )}
   )
   private boolean aetheris$replayTabList(boolean down) {
      return Replay.active() ? Replay.playerListDown() : down;
   }

   @ModifyExpressionValue(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/Minecraft;isIntegratedServerRunning()Z"
      )}
   )
   private boolean aetheris$replayOwnWorld(boolean running) {
      return Replay.singleplayer(running);
   }
}
