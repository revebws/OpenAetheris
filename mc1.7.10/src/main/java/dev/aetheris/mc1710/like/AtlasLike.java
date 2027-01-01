package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_83717615;

public interface AtlasLike {
   default C_74688326 getMissingSprite() {
      return ((C_83717615)this).f_89272262;
   }
}
