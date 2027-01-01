package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_81592558;

public interface ItemBlockLike {
   default C_81592558 getBlock() {
      return ((C_71827890)this).f_03056041;
   }
}
