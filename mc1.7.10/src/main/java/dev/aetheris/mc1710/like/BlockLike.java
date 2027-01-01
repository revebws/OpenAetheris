package dev.aetheris.mc1710.like;

import net.minecraft.block.state.IBlockState;
import net.minecraft.unmapped.C_13378080;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.util.BlockPos;

public interface BlockLike {
   default IBlockState getDefaultState() {
      return IBlockState.of((C_81592558)this, 0);
   }

   default IBlockState getStateFromMeta(int meta) {
      return IBlockState.of((C_81592558)this, meta);
   }

   default int getMetaFromState(IBlockState s) {
      return s.getMeta();
   }

   default C_13378080 getMapColor(IBlockState s) {
      return ((C_81592558)this).m_97857476(s.getMeta());
   }

   default boolean isReplaceable(C_64041439 world, BlockPos at) {
      return this == C_53524147.f_47633165 ? (world.m_06541281(at.getX(), at.getY(), at.getZ()) & 7) == 0 : ((C_81592558)this).m_80029306().m_12141751();
   }
}
