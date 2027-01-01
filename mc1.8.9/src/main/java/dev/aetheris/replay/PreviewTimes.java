package dev.aetheris.replay;

import java.util.function.LongPredicate;

public record PreviewTimes(long begin, long step, int renders) {
   public static PreviewTimes of(long at, long step, int images, long tickBegin, long tickEnd, long end) {
      long length = step * (images - 1);
      long begin = Math.max(tickBegin, Math.min(at, Math.min(tickEnd, end) - length));
      begin = Math.min(begin, end);
      long fit = step <= 0L ? images : (end - begin) / step + 1L;
      return new PreviewTimes(begin, step, (int)Math.min((long)images, fit));
   }

   public long at(int render) {
      return this.begin + render * this.step;
   }

   public static long first(long from, long to, LongPredicate late) {
      while (from < to) {
         long middle = from + (to - from) / 2L;
         if (late.test(middle)) {
            to = middle;
         } else {
            from = middle + 1L;
         }
      }

      return from;
   }
}
