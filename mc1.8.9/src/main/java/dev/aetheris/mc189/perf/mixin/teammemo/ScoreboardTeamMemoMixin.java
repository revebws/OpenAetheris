package dev.aetheris.mc189.perf.mixin.teammemo;

import dev.aetheris.mc189.perf.team.TeamMemo;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_97595263;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_73166169.class})
public abstract class ScoreboardTeamMemoMixin implements TeamMemo.Board {
   @Unique
   private int aetheris$teamEpoch;

   @Override
   public int aetheris$teamEpoch() {
      return this.aetheris$teamEpoch;
   }

   @Inject(
      method = {"addPlayerToTeam"},
      at = {@At("HEAD"), @At("RETURN")}
   )
   private void aetheris$memberAdded(String player, String team, CallbackInfoReturnable<Boolean> cir) {
      this.aetheris$teamEpoch++;
   }

   @Inject(
      method = {"removePlayerFromTeam"},
      at = {@At("HEAD"), @At("RETURN")}
   )
   private void aetheris$memberRemoved(String player, C_97595263 team, CallbackInfo ci) {
      this.aetheris$teamEpoch++;
   }

   @Inject(
      method = {"removeTeam"},
      at = {@At("HEAD"), @At("RETURN")}
   )
   private void aetheris$teamRemoved(C_97595263 team, CallbackInfo ci) {
      this.aetheris$teamEpoch++;
   }
}
