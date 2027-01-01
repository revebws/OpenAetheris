package dev.aetheris.net;

import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

public final class NestedText {
   static final long COPIES = 4000000L;
   static final long LETTERS = 65536L;
   private static final int DEPTH = 1000;
   private static final int TOO_MUCH = -1;

   private NestedText() {
   }

   public static <T> boolean fits(T text, NestedText.Reader<T> reader) {
      return copies(text, reader) != -1L;
   }

   public static <T> long copies(T text, NestedText.Reader<T> reader) {
      NestedText.Work work = work(text, reader, new IdentityHashMap<>(), new IdentityHashMap<>(), 0);
      return work == null ? -1L : work.copies;
   }

   private static <T> NestedText.Work work(T text, NestedText.Reader<T> reader, Map<T, NestedText.Work> known, Map<T, NestedText.Work> overs, int depth) {
      NestedText.Work work = known.get(text);
      if (work != null) {
         return work;
      } else {
         T over = overs == null ? null : reader.hover(text);
         if (depth <= 1000 && (over == null || work(over, reader, overs, null, 0) != null)) {
            work = new NestedText.Work();
            work.letters = reader.letters(text);

            for (T part : reader.parts(text)) {
               NestedText.Work inside = work(part, reader, known, overs, depth + 1);
               if (inside == null) {
                  return null;
               }

               work.texts = work.texts + inside.texts;
               work.whole = work.whole + inside.whole;
               work.copies = work.copies + inside.copies + inside.whole;
               work.letters = work.letters + inside.letters;
               if (work.copies > 4000000L || work.letters > 65536L) {
                  return null;
               }
            }

            work.whole = work.whole + work.texts;
            known.put(text, work);
            return work.letters > 65536L ? null : work;
         } else {
            return null;
         }
      }
   }

   public interface Reader<T> {
      int letters(T var1);

      List<? extends T> parts(T var1);

      T hover(T var1);
   }

   private static final class Work {
      long texts = 1L;
      long whole;
      long copies;
      long letters;
   }
}
