package dev.aetheris.mc189;

import java.util.function.BooleanSupplier;
import net.minecraft.unmapped.C_42232651;

public final class InventoryPose {
   private static C_42232651 preview;

   private InventoryPose() {
   }

   public static boolean active(C_42232651 player) {
      return preview == player;
   }

   public static boolean render(C_42232651 player, BooleanSupplier draw) {
      C_42232651 before = preview;
      preview = player;

      boolean var3;
      try {
         var3 = draw.getAsBoolean();
      } finally {
         preview = before;
      }

      return var3;
   }
}
