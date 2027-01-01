package dev.aetheris.ui;

import java.util.Arrays;
import java.util.Locale;
import java.util.function.Function;

public final class SlotSearch<T> {
   private final Function<T, String> text;
   private final Object[] items;
   private final String[] texts;
   private final boolean[] known;
   private final boolean[] fits;
   private String search = "";
   private int matches;

   public SlotSearch(int slots, Function<T, String> text) {
      this.text = text;
      this.items = new Object[slots];
      this.texts = new String[slots];
      this.known = new boolean[slots];
      this.fits = new boolean[slots];
   }

   public int slots() {
      return this.items.length;
   }

   public void type(String typed) {
      String plain = plain(typed);
      if (!plain.equals(this.search)) {
         this.search = plain;
         Arrays.fill(this.known, false);
         Arrays.fill(this.fits, false);
         this.matches = 0;
      }
   }

   public boolean isEmpty() {
      return this.search.isEmpty();
   }

   public boolean look(int slot, T item) {
      if (this.items[slot] != item) {
         this.items[slot] = item;
         this.texts[slot] = null;
         this.known[slot] = false;
      }

      if (!this.known[slot]) {
         this.known[slot] = true;
         if (item != null && this.texts[slot] == null) {
            this.texts[slot] = plain(this.text.apply(item));
         }

         boolean now = item != null && fits(this.texts[slot], this.search);
         this.matches = this.matches + ((now ? 1 : 0) - (this.fits[slot] ? 1 : 0));
         this.fits[slot] = now;
      }

      return this.fits[slot];
   }

   public int matches() {
      return this.matches;
   }

   public static boolean fits(String text, String search) {
      int at = 0;

      while (at < search.length()) {
         int end = search.indexOf(32, at);
         if (end == -1) {
            end = search.length();
         }

         if (!text.contains(search.substring(at, end))) {
            return false;
         }

         at = end + 1;
      }

      return true;
   }

   public static String plain(String text) {
      if (text.indexOf(167) != -1) {
         StringBuilder out = new StringBuilder(text.length());

         for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) == 167 && i + 1 < text.length() && text.charAt(i + 1) != '\n') {
               i++;
            } else if (text.charAt(i) != 167) {
               out.append(text.charAt(i));
            }
         }

         text = out.toString();
      }

      return text.toLowerCase(Locale.ROOT).strip();
   }
}
