package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_64041439.class})
public abstract class RecordWorldMixin {
   @Inject(
      method = {"setBlockState(Lnet/minecraft/util/BlockPos;Lnet/minecraft/block/state/IBlockState;I)Z"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordBlock(C_32594356 pos, C_15815210 state, int flags, CallbackInfoReturnable<Boolean> cir) {
      if ((Object)this instanceof C_34399650 && Recorder.isWriting()) {
         Recorder.localBlock(pos, state);
      }
   }

   @Inject(
      method = {"playAuxSFXAtEntity"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordAux(C_40996800 player, int type, C_32594356 pos, int data, CallbackInfo ci) {
      if ((Object)this instanceof C_34399650 && Recorder.isWriting()) {
         Recorder.localAux(type, pos, data);
      }
   }

   @Inject(
      method = {"sendBlockBreakProgress"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordBreak(int breaker, C_32594356 pos, int progress, CallbackInfo ci) {
      if ((Object)this instanceof C_34399650 && Recorder.isWriting()) {
         Recorder.localBreak(breaker, pos, progress);
      }
   }
}
