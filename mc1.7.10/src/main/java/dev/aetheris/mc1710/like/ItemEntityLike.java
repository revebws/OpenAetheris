package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_06774341;

public interface ItemEntityLike {
   default int getAge() {
      return ((C_06774341)this).f_48081161;
   }
}
