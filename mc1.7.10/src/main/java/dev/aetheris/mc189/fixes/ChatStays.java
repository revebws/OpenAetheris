package dev.aetheris.mc189.fixes;

import net.minecraft.unmapped.C_63704535;
import net.minecraft.unmapped.C_67960412;
import net.minecraft.unmapped.C_85740840;
import net.minecraft.unmapped.C_95740812;

public final class ChatStays {
   private static C_85740840 kept;
   public static boolean off;

   private ChatStays() {
   }

   static boolean chat(C_85740840 screen) {
      return !off && screen instanceof C_63704535 && !(screen instanceof C_95740812);
   }

   public static boolean mayClose(C_85740840 open) {
      return !chat(open);
   }

   public static void changing(C_85740840 open, C_85740840 next) {
      if (!(next instanceof C_67960412)) {
         kept = null;
      } else if (!(open instanceof C_67960412)) {
         kept = chat(open) ? open : null;
      }
   }

   public static C_85740840 afterTerrain(C_85740840 open, C_85740840 next, boolean alive) {
      return next == null && alive && open instanceof C_67960412 ? kept : next;
   }
}
