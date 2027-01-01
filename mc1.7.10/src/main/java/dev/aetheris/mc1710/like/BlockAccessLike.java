package dev.aetheris.mc1710.like;

import net.minecraft.block.state.IBlockState;
import net.minecraft.unmapped.C_28105876;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_46108969;
import net.minecraft.util.BlockPos;

public interface BlockAccessLike {
   default IBlockState getBlockState(BlockPos p) {
      C_46108969 w = (C_46108969)this;
      int x = p.getX();
      int y = p.getY();
      int z = p.getZ();
      return IBlockState.of(w.m_33234383(x, y, z), w.m_06541281(x, y, z));
   }

   default C_40735137 getTileEntity(BlockPos p) {
      return ((C_46108969)this).m_40611090(p.getX(), p.getY(), p.getZ());
   }

   default boolean isAirBlock(BlockPos p) {
      return ((C_46108969)this).m_64558657(p.getX(), p.getY(), p.getZ());
   }

   default int getCombinedLight(BlockPos p, int least) {
      return ((C_46108969)this).m_72193523(p.getX(), p.getY(), p.getZ(), least);
   }

   default C_28105876 getBiomeGenForCoords(BlockPos p) {
      return ((C_46108969)this).m_25174963(p.getX(), p.getZ());
   }
}
