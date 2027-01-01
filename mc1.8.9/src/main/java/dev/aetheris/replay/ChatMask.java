package dev.aetheris.replay;

public final class ChatMask {
   public static final String HIDDEN = "***";

   private ChatMask() {
   }

   public static String mask(String text) {
      int start = 0;

      while (start < text.length() && text.charAt(start) <= ' ') {
         start++;
      }

      if (start != text.length() && text.charAt(start) == '/') {
         int end = start;

         while (end < text.length() && text.charAt(end) > ' ') {
            end++;
         }

         return end == text.length() ? text : text.substring(0, end) + " ***";
      } else {
         return text;
      }
   }
}
