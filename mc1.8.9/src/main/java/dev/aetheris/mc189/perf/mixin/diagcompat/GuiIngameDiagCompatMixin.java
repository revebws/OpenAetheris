package dev.aetheris.mc189.perf.mixin.diagcompat;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.diag.CompatCat;
import net.minecraft.unmapped.C_97866173;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_97866173.class})
public abstract class GuiIngameDiagCompatMixin {
   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderTooltip(Lnet/minecraft/client/gui/ScaledResolution;F)V"
      )}
   )
   private void aetheris$hotbarEnter(float partialTicks, CallbackInfo ci) {
      CompatCat.push(12, CompatRecorder.scopeDepth());
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/gui/GuiIngame;renderTooltip(Lnet/minecraft/client/gui/ScaledResolution;F)V"
      )}
   )
   private void aetheris$hotbarLeave(float partialTicks, CallbackInfo ci) {
      CompatCat.pop();
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderBossHealth()V"
      )}
   )
   private void aetheris$bossEnter(float partialTicks, CallbackInfo ci) {
      CompatCat.push(18, CompatRecorder.scopeDepth());
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/gui/GuiIngame;renderBossHealth()V"
      )}
   )
   private void aetheris$bossLeave(float partialTicks, CallbackInfo ci) {
      CompatCat.pop();
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderPlayerStats(Lnet/minecraft/client/gui/ScaledResolution;)V"
      )}
   )
   private void aetheris$statsEnter(float partialTicks, CallbackInfo ci) {
      CompatCat.push(13, CompatRecorder.scopeDepth());
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/gui/GuiIngame;renderPlayerStats(Lnet/minecraft/client/gui/ScaledResolution;)V"
      )}
   )
   private void aetheris$statsLeave(float partialTicks, CallbackInfo ci) {
      CompatCat.pop();
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderExpBar(Lnet/minecraft/client/gui/ScaledResolution;I)V"
      )}
   )
   private void aetheris$expEnter(float partialTicks, CallbackInfo ci) {
      CompatCat.push(14, CompatRecorder.scopeDepth());
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/gui/GuiIngame;renderExpBar(Lnet/minecraft/client/gui/ScaledResolution;I)V"
      )}
   )
   private void aetheris$expLeave(float partialTicks, CallbackInfo ci) {
      CompatCat.pop();
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiIngame;renderScoreboard(Lnet/minecraft/scoreboard/ScoreObjective;Lnet/minecraft/client/gui/ScaledResolution;)V"
      )}
   )
   private void aetheris$sidebarEnter(float partialTicks, CallbackInfo ci) {
      CompatCat.push(15, CompatRecorder.scopeDepth());
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/gui/GuiIngame;renderScoreboard(Lnet/minecraft/scoreboard/ScoreObjective;Lnet/minecraft/client/gui/ScaledResolution;)V"
      )}
   )
   private void aetheris$sidebarLeave(float partialTicks, CallbackInfo ci) {
      CompatCat.pop();
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiNewChat;drawChat(I)V"
      )}
   )
   private void aetheris$chatEnter(float partialTicks, CallbackInfo ci) {
      CompatCat.push(16, CompatRecorder.scopeDepth());
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/gui/GuiNewChat;drawChat(I)V"
      )}
   )
   private void aetheris$chatLeave(float partialTicks, CallbackInfo ci) {
      CompatCat.pop();
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/GuiPlayerTabOverlay;renderPlayerlist(ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreObjective;)V"
      )}
   )
   private void aetheris$tabEnter(float partialTicks, CallbackInfo ci) {
      CompatCat.push(17, CompatRecorder.scopeDepth());
   }

   @Inject(
      method = {"renderGameOverlay"},
      at = {@At(
         value = "INVOKE",
         shift = Shift.AFTER,
         target = "Lnet/minecraft/client/gui/GuiPlayerTabOverlay;renderPlayerlist(ILnet/minecraft/scoreboard/Scoreboard;Lnet/minecraft/scoreboard/ScoreObjective;)V"
      )}
   )
   private void aetheris$tabLeave(float partialTicks, CallbackInfo ci) {
      CompatCat.pop();
   }
}
