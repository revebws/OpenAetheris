package dev.aetheris.mc189.perf.mixin.teammemo;

import dev.aetheris.mc189.perf.team.TeamMemo;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_72624737;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_74425583;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_74425583.class})
public abstract class EntityLivingBaseTeamMemoMixin extends C_42232651 implements TeamMemo.Holder {
   @Unique
   private C_73166169 aetheris$teamBoard;
   @Unique
   private int aetheris$teamEpoch;
   @Unique
   private Object aetheris$teamKey;
   @Unique
   private C_72624737 aetheris$team;
   @Unique
   private C_73166169 aetheris$teamAsked;
   @Unique
   private boolean aetheris$teamChecking;

   protected EntityLivingBaseTeamMemoMixin(C_64041439 world) {
      super(world);
   }

   @Override
   public boolean aetheris$teamKept(C_73166169 board, Object key, CallbackInfoReturnable<C_72624737> cir) {
      this.aetheris$teamAsked = null;
      this.aetheris$teamChecking = false;
      if (TeamMemo.on() && board != null) {
         int epoch = ((TeamMemo.Board)board).aetheris$teamEpoch();
         if (board == this.aetheris$teamBoard && epoch == this.aetheris$teamEpoch && key == this.aetheris$teamKey) {
            if (TeamMemo.COUNT) {
               TeamMemo.hit();
               if (TeamMemo.CHECK) {
                  this.aetheris$teamChecking = true;
                  return false;
               }
            }

            cir.setReturnValue(this.aetheris$team);
            return true;
         } else {
            if (TeamMemo.COUNT) {
               TeamMemo.miss();
            }

            this.aetheris$teamBoard = null;
            this.aetheris$teamKey = key;
            this.aetheris$teamEpoch = epoch;
            this.aetheris$teamAsked = board;
            return false;
         }
      } else {
         this.aetheris$teamBoard = null;
         return false;
      }
   }

   @Override
   public void aetheris$teamAnswered(C_72624737 team) {
      if (this.aetheris$teamAsked != null) {
         this.aetheris$team = team;
         this.aetheris$teamBoard = this.aetheris$teamAsked;
         this.aetheris$teamAsked = null;
      } else if (this.aetheris$teamChecking) {
         this.aetheris$teamChecking = false;
         TeamMemo.check(this.aetheris$team, team);
      }
   }

   @Inject(
      method = {"getTeam"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void aetheris$keptTeam(CallbackInfoReturnable<C_72624737> cir) {
      this.aetheris$teamKept(this.f_94306729.m_63054104(), this.m_90846921(), cir);
   }

   @Inject(
      method = {"getTeam"},
      at = {@At("RETURN")}
   )
   private void aetheris$keepTeam(CallbackInfoReturnable<C_72624737> cir) {
      this.aetheris$teamAnswered(cir.getReturnValue());
   }
}
