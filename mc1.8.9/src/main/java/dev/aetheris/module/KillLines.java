package dev.aetheris.module;

import java.util.Locale;
import java.util.regex.Pattern;

public final class KillLines {
   private static final Pattern KILLED = Pattern.compile("\\b(kill(s|ed)?|slain|slew|defeated)\\b");

   private KillLines() {
   }

   public static boolean tells(String line, String victim, String killer) {
      if (line.indexOf(58) < 0 && !victim.equals(killer)) {
         String s = line.trim();
         int died = at(s, victim);
         int did = at(s, killer);
         if (died >= 0 && did >= 0) {
            return died == 0 ? did > 0 : did == 0 && !s.substring(0, died).endsWith(" by ") && KILLED.matcher(s.toLowerCase(Locale.ROOT)).find();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static int at(String line, String name) {
      if (name.isEmpty()) {
         return -1;
      } else {
         for (int i = line.indexOf(name); i >= 0; i = line.indexOf(name, i + 1)) {
            int end = i + name.length();
            if ((i == 0 || !part(line.charAt(i - 1))) && (end == line.length() || !part(line.charAt(end)))) {
               return i;
            }
         }

         return -1;
      }
   }

   private static boolean part(char c) {
      return c == '_' || Character.isLetterOrDigit(c);
   }
}
