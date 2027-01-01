package dev.aetheris.mc1710.like;

import net.minecraft.unmapped.C_90532916;

public interface ProviderLike {
   default int getDimensionId() {
      return ((C_90532916)this).f_09977150;
   }

   default boolean getHasNoSky() {
      return ((C_90532916)this).f_98952613;
   }

   default float[] getLightBrightnessTable() {
      return ((C_90532916)this).f_71111943;
   }
}
