package dev.aetheris.mc189.perf.mixin.sidebarmemo;

import dev.aetheris.mc189.perf.text.SidebarMemo;
import net.minecraft.unmapped.C_73166169;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_73166169.class})
public abstract class ScoreboardSidebarMemoMixin {
   @Inject(
      method = {"removeObjectiveFromEntity", "removeObjective", "setObjectiveInDisplaySlot", "removeTeam", "removePlayerFromTeam", "onObjectiveDisplayNameChanged", "m_92686379", "sendTeamUpdate"},
      at = {@At("HEAD")}
   )
   private void aetheris$sidebarChanged(CallbackInfo ci) {
      SidebarMemo.changed();
   }

   @Inject(
      method = {"addScoreObjective", "createTeam", "addPlayerToTeam", "removePlayerFromTeams"},
      at = {@At("HEAD")}
   )
   private void aetheris$sidebarAdded(CallbackInfoReturnable<?> cir) {
      SidebarMemo.changed();
   }
}
