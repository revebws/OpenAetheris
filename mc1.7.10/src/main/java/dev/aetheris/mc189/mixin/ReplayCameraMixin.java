package dev.aetheris.mc189.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_35412243;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_97929192;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({C_03140863.class})
public abstract class ReplayCameraMixin {
   @Shadow
   private Minecraft f_61271335;
   @Shadow
   private float f_94566859;
   @Shadow
   private float f_40701228;

   @WrapMethod(
      method = {"updateFovModifierHand"}
   )
   private void aetheris$replayFovOfOthers(Operation<Void> original) {
      if (this.f_61271335.f_63700667 instanceof C_57778754) {
         original.call();
      } else {
         this.f_40701228 = this.f_94566859;
         this.f_94566859 = this.f_94566859 + (1.0F - this.f_94566859) * 0.5F;
      }
   }

   @WrapMethod(
      method = {"renderHand"}
   )
   private void aetheris$replayHand(float partialTicks, int pass, Operation<Void> original) {
      if (Replay.hand() instanceof C_97929192 other) {
         C_97929192 var9 = this.f_61271335.f_28396371;
         this.f_61271335.f_28396371 = other;

         try {
            original.call(partialTicks, pass);
         } finally {
            this.f_61271335.f_28396371 = var9;
         }
      } else {
         original.call(partialTicks, pass);
      }
   }

   @WrapWithCondition(
      method = {"renderHand"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/ItemRenderer;renderHandF(F)V"
      )}
   )
   private boolean aetheris$replayNoHand(C_35412243 renderer, float partialTicks) {
      return !Replay.noHand();
   }
}
