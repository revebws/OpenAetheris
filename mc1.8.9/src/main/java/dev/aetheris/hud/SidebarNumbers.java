package dev.aetheris.hud;

public final class SidebarNumbers {
   private SidebarNumbers() {
   }

   public static boolean onlyOrder(int[] scores) {
      if (scores.length >= 2) {
         long step = (long)scores[1] - scores[0];
         if (step != 0L && step != 1L) {
            return false;
         } else {
            for (int i = 2; i < scores.length; i++) {
               if ((long)scores[i] - scores[i - 1] != step) {
                  return false;
               }
            }

            return true;
         }
      } else {
         return scores.length == 0 || scores[0] == 0 || scores[0] == 1;
      }
   }
}
