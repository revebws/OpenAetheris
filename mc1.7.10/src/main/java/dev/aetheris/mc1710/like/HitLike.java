package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_24654288;
import net.minecraft.util.BlockPos;

public interface HitLike {
   default BlockPos getBlockPos() {
      C_24654288 t = (C_24654288)this;
      return new BlockPos(t.f_79497105, t.f_09533029, t.f_04223298);
   }
}
