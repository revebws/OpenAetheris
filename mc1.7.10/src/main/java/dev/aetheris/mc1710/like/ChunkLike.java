package dev.aetheris.mc1710.like;

import java.util.Map;
import net.minecraft.block.state.IBlockState;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.util.BlockPos;

public interface ChunkLike {
   default IBlockState getBlockState(BlockPos p) {
      C_14917579 c = (C_14917579)this;
      return IBlockState.of(this.getBlock(p), c.m_41075785(p.getX() & 15, p.getY(), p.getZ() & 15));
   }

   default C_81592558 getBlock(BlockPos p) {
      return ((C_14917579)this).m_55540380(p.getX() & 15, p.getY(), p.getZ() & 15);
   }

   default BlockPos getPrecipitationHeight(BlockPos p) {
      return new BlockPos(p.getX(), ((C_14917579)this).m_58209493(p.getX() & 15, p.getZ() & 15), p.getZ());
   }

   default boolean isLoaded() {
      return ((C_14917579)this).f_20966510;
   }

   default Map<Object, C_40735137> getTileEntityMap() {
      return ((C_14917579)this).f_39463725;
   }
}
