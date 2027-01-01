package dev.aetheris.mc189.world;

import java.util.function.IntFunction;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_81592558;

public final class CarriedBlock {
   private CarriedBlock() {
   }

   public static C_15815210 state(int id, IntFunction<C_15815210> game) {
      try {
         return game.apply(id);
      } catch (RuntimeException var3) {
         return C_81592558.m_64320102(id & 4095).m_52891069();
      }
   }
}
