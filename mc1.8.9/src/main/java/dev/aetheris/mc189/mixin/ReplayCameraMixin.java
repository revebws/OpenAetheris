package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_57778754;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03140863.class})
public abstract class ReplayCameraMixin {
   @Shadow
   private Minecraft f_61271335;

   @WrapMethod(
      method = {"renderHand"}
   )
   private void aetheris$replayHand(float partialTicks, int pass, Operation<Void> original) {
      C_57778754 other = Replay.hand();
      if (other == null) {
         original.call(partialTicks, pass);
      } else {
         C_57778754 own = this.f_61271335.f_28396371;
         this.f_61271335.f_28396371 = other;

         try {
            original.call(partialTicks, pass);
         } finally {
            this.f_61271335.f_28396371 = own;
         }
      }
   }

   @ModifyExpressionValue(
      method = {"renderHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/multiplayer/PlayerControllerMP;isSpectator()Z"
      )}
   )
   private boolean aetheris$replaySpectator(boolean own) {
      C_57778754 other = Replay.hand();
      return other == null ? own : other.m_13836848();
   }

   @WrapWithCondition(
      method = {"renderHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemRenderer;renderItemInFirstPerson(F)V"
      )}
   )
   private boolean aetheris$replayNoHand(C_35412243 renderer, float partialTicks) {
      return !Replay.noHand();
   }
}
