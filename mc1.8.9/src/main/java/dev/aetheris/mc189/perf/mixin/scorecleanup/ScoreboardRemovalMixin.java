package dev.aetheris.mc189.perf.mixin.scorecleanup;

import net.minecraft.unmapped.C_30593188;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97595263;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({C_88014908.class})
public abstract class ScoreboardRemovalMixin {
   @Redirect(
      method = {"handleTeams"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/scoreboard/Scoreboard;removeTeam(Lnet/minecraft/scoreboard/ScorePlayerTeam;)V"
      )}
   )
   private void aetheris$removeTeam(C_73166169 board, C_97595263 team) {
      if (team != null) {
         board.m_18544454(team);
      }
   }

   @Redirect(
      method = {"handleScoreboardObjective"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/scoreboard/Scoreboard;removeObjective(Lnet/minecraft/scoreboard/ScoreObjective;)V"
      )}
   )
   private void aetheris$removeObjective(C_73166169 board, C_30593188 objective) {
      if (objective != null) {
         board.m_03546530(objective);
      }
   }
}
