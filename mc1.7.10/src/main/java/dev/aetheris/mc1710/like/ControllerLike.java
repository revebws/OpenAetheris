package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_34267874;
import net.minecraft.unmapped.C_36868821;

public interface ControllerLike {
   default boolean getIsHittingBlock() {
      return ((C_34267874)this).f_02920086;
   }

   default C_36868821 getCurrentGameType() {
      return ((C_34267874)this).f_14768439;
   }
}
