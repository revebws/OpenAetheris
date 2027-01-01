package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_40735137;
import net.minecraft.util.BlockPos;

public interface TileEntityLike {
   default BlockPos getPos() {
      C_40735137 t = (C_40735137)this;
      return new BlockPos(t.f_07118142, t.f_33969464, t.f_77944174);
   }
}
