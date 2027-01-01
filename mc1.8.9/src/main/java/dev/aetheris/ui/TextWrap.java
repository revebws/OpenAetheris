package dev.aetheris.ui;

public final class TextWrap {
   private static final int PIECE = 256;
   private static final int CODES = 32;

   private TextWrap() {
   }

   public static String wrap(String text, int width, TextWrap.Measure font) {
      width = Math.max(0, width);
      StringBuilder out = null;
      String codes = "";
      int from = 0;

      while (true) {
         int left = codes.length() + text.length() - from;
         String line = codes + text.substring(from, Math.min(text.length(), from + 256));
         int size = font.size(line, width);
         if (size >= line.length() - 1 && line.length() < left) {
            line = codes + text.substring(from);
            size = font.size(line, width);
         }

         if (size >= left) {
            return out == null ? text : out.append(line).toString();
         }

         int to = from + Math.max(0, size - codes.length());
         if (to == from && !isBreak(text.charAt(from))) {
            to++;
         }

         if (out == null) {
            out = new StringBuilder(text.length() + 64);
         }

         line = line.substring(0, codes.length() + to - from);
         out.append(line).append('\n');
         codes = codes(line);
         from = to < text.length() && isBreak(text.charAt(to)) ? to + 1 : to;
      }
   }

   private static boolean isBreak(char c) {
      return c == ' ' || c == '\n';
   }

   private static String codes(String line) {
      StringBuilder b = new StringBuilder();

      for (int i = line.indexOf(167); i >= 0 && i + 1 < line.length(); i = line.indexOf(167, i + 1)) {
         char c = line.charAt(i + 1);
         boolean colour = "0123456789abcdefABCDEF".indexOf(c) >= 0;
         if (colour || (c == 'r' || c == 'R') && b.length() >= 32) {
            b.setLength(0);
         }

         if (colour || "klmnorKLMNOR".indexOf(c) >= 0 && (b.length() < 32 || b.indexOf("§" + c) < 0)) {
            b.append('§').append(c);
         }
      }

      return b.toString();
   }

   public interface Measure {
      int size(String var1, int var2);
   }
}
