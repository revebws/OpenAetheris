package dev.aetheris.mc189.perf.text;

public final class ChatMemo {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.chatMemoAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.chatMemoCheck");
   public static final boolean COUNT = AB || CHECK;
   private static long kept;
   private static long built;
   private static long checks;
   private static long mismatches;
   private static boolean rowOn = !AB;
   private static int row;

   private ChatMemo() {
   }

   public static boolean on() {
      return rowOn;
   }

   public static void kept() {
      if (COUNT) {
         kept++;
      }
   }

   public static void built() {
      if (COUNT) {
         built++;
      }
   }

   public static void checked(boolean same) {
      checks++;
      if (!same) {
         mismatches++;
      }
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + kept + "," + built + "," + checks + "," + mismatches;
      mismatches = 0L;
      checks = 0L;
      built = 0L;
      kept = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }

   public interface Holder {
      String aetheris$formatted();

      void aetheris$formatted(String var1);
   }
}
