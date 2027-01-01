package dev.aetheris.mc189.perf.text;

import dev.aetheris.mc189.diag.ThreadCycles;
import dev.aetheris.mc189.perf.alloc.CutAlloc;
import java.util.regex.Pattern;

public final class StripMemo {
   public static volatile boolean on = !"false".equalsIgnoreCase(System.getProperty("aetheris.stripMemo"));
   public static volatile Thread timed;
   public static long cycles;
   private static final int BITS = 9;
   private static final StripMemo.Entry[] SLOTS = new StripMemo.Entry[512];
   private static final String CODES = "(?i)§[0-9A-FK-OR]";

   private StripMemo() {
   }

   public static String strip(String text, Pattern codes) {
      if (timed != null && Thread.currentThread() == timed) {
         long c0 = ThreadCycles.now();
         String out = stripNow(text, codes);
         long c1 = ThreadCycles.now();
         if (c0 >= 0L && c1 >= c0) {
            cycles += c1 - c0;
         }

         return out;
      } else {
         return stripNow(text, codes);
      }
   }

   private static String stripNow(String text, Pattern codes) {
      if (!on) {
         return replace(text, codes);
      } else {
         int h = text.hashCode();
         int i = (h ^ h >>> 16) & 511;
         StripMemo.Entry e = SLOTS[i];
         if (e != null && e.in == text) {
            return e.out;
         } else {
            String out = replace(text, codes);
            SLOTS[i] = new StripMemo.Entry(text, out);
            return out;
         }
      }
   }

   private static String replace(String text, Pattern codes) {
      if (CutAlloc.STRIP && !CutAlloc.abOld()) {
         if ((codes.flags() & -3) == 0 && "(?i)§[0-9A-FK-OR]".equals(codes.pattern())) {
            String out = codes(text);
            if (CutAlloc.CHECK) {
               String v = codes.matcher(text).replaceAll("");
               CutAlloc.check(CutAlloc.Item.STRIP, v.equals(out) && v == text == (out == text), v + " / " + out);
            }

            return out;
         } else {
            if (CutAlloc.CHECK) {
               CutAlloc.check(
                  CutAlloc.Item.STRIP, false, "pattern " + codes.pattern() + " with flags " + codes.flags() + " is not vanilla's: the regex strips it"
               );
            }

            return codes.matcher(text).replaceAll("");
         }
      } else {
         return codes.matcher(text).replaceAll("");
      }
   }

   static String codes(String s) {
      int n = s.length();
      char[] out = null;
      int w = 0;

      for (int i = 0; i < n; i++) {
         char c = s.charAt(i);
         if (c == 167 && i + 1 < n && isCode(s.charAt(i + 1))) {
            if (out == null) {
               out = new char[n];
               s.getChars(0, i, out, 0);
               w = i;
            }

            i++;
         } else if (out != null) {
            out[w++] = c;
         }
      }

      return out == null ? s : new String(out, 0, w);
   }

   private static boolean isCode(char c) {
      return c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F' || c >= 'k' && c <= 'o' || c >= 'K' && c <= 'O' || c == 'r' || c == 'R';
   }

   private record Entry(String in, String out) {
   }
}
