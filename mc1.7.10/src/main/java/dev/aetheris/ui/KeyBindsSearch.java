package dev.aetheris.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Predicate;

public final class KeyBindsSearch {
   public static final String HINT = "Search by name or key";
   public static final String RESET_QUESTION = "Reset all key binds?";
   public static final String RESET_TEXT = "Every key bind goes back to its default key.";
   private static final int NAMED = 5;
   private static final int NAME_LENGTH = 32;

   private KeyBindsSearch() {
   }

   public static String others(List<String> names) {
      StringBuilder text = new StringBuilder("Also used by ");

      for (int i = 0; i < Math.min(5, names.size()); i++) {
         String name = names.get(i);
         text.append(i == 0 ? "" : ", ").append(name.length() > 32 ? name.substring(0, 31).trim() + "…" : name);
      }

      return names.size() <= 5 ? text.toString() : text.append(" and ").append(names.size() - 5).append(" more").toString();
   }

   public static boolean matches(String query, String name, String category, String key) {
      String text = (name + " " + category).toLowerCase(Locale.ROOT);
      String keyName = key.toLowerCase(Locale.ROOT);
      String words = query.toLowerCase(Locale.ROOT).trim();

      for (String word : words.split("\\s+")) {
         if (!text.contains(word) && !word.equals(keyName)) {
            return keyName.equals(words);
         }
      }

      return true;
   }

   public static <T> List<T> rows(List<T> all, Predicate<T> heading, Predicate<T> fits) {
      List<T> shown = new ArrayList<>();
      T category = null;

      for (T row : all) {
         if (heading.test(row)) {
            category = row;
         } else if (fits.test(row)) {
            if (category != null) {
               shown.add(category);
               category = null;
            }

            shown.add(row);
         }
      }

      return shown;
   }
}
