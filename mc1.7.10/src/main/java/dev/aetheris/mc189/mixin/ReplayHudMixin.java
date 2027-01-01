package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class ReplayHudMixin {
   @Inject(
      method = {"renderGameOverlay"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$replayHideHud(float partialTicks, boolean screen, int mouseX, int mouseY, CallbackInfo ci) {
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
