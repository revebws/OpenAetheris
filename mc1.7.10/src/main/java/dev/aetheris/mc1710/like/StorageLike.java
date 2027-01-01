package dev.aetheris.mc1710.like;

import net.minecraft.block.state.IBlockState;
import net.minecraft.unmapped.C_56057114;

public interface StorageLike {
   default IBlockState get(int x, int y, int z) {
      C_56057114 s = (C_56057114)this;
      return IBlockState.of(s.m_73544726(x, y, z), s.m_96291747(x, y, z));
   }
}
