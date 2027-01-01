package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Recorder;
import net.minecraft.block.state.IBlockState;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.util.BlockPos;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({C_64041439.class})
public abstract class RecordWorldMixin {
   @Inject(
      method = {"setBlock(IIILnet/minecraft/block/Block;II)Z"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordBlock(int x, int y, int z, C_81592558 block, int meta, int flags, CallbackInfoReturnable<Boolean> cir) {
      if ((Object)this instanceof C_34399650 && Recorder.isWriting()) {
         Recorder.localBlock(new BlockPos(x, y, z), IBlockState.of(block, meta));
      }
   }

   @Inject(
      method = {"setBlockMetadata"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordData(int x, int y, int z, int meta, int flags, CallbackInfoReturnable<Boolean> cir) {
      if ((Object)this instanceof C_34399650 world && Recorder.isWriting()) {
         Recorder.localBlock(new BlockPos(x, y, z), IBlockState.of(world.m_33234383(x, y, z), meta));
      }
   }

   @Inject(
      method = {"playAuxSFXAtEntity"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordAux(C_40996800 player, int type, int x, int y, int z, int data, CallbackInfo ci) {
      if ((Object)this instanceof C_34399650 && Recorder.isWriting()) {
         Recorder.localAux(type, new BlockPos(x, y, z), data);
      }
   }

   @Inject(
      method = {"sendBlockBreakProgress"},
      at = {@At("HEAD")}
   )
   private void aetheris$recordBreak(int breaker, int x, int y, int z, int progress, CallbackInfo ci) {
      if ((Object)this instanceof C_34399650 && Recorder.isWriting()) {
         Recorder.localBreak(breaker, new BlockPos(x, y, z), progress);
      }
   }
}
