package dev.aetheris.replay;

import java.util.ArrayDeque;

public final class Notices {
   public static final long SHOWN_MILLIS = 6000L;
   private static final int MOST = 4;
   private final ArrayDeque<String> waiting = new ArrayDeque<>();
   private long until;

   public synchronized void add(String text) {
      if (!this.waiting.contains(text) && this.waiting.size() < 4) {
         this.waiting.add(text);
      }
   }

   public synchronized String current(long now) {
      if (this.waiting.isEmpty()) {
         return null;
      } else {
         if (this.until == 0L) {
            this.until = now + 6000L;
         } else if (now >= this.until) {
            this.waiting.remove();
            this.until = this.waiting.isEmpty() ? 0L : now + 6000L;
         }

         return this.waiting.peek();
      }
   }
}
