package dev.aetheris.mc189.features;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

public final class ChatLayout<S, L> {
   private final Function<S, List<L>> cut;
   private List<L> lines;
   private List<S> messages = List.of();
   private int next;
   private int[] room = new int[]{0};
   private Map<S, Integer> deleted;

   public ChatLayout(Function<S, List<L>> cut) {
      this.cut = cut;
   }

   public void start(List<S> messages, List<L> lines, int limit) {
      this.messages = messages;
      this.lines = lines;
      this.next = 0;
      this.room = new int[]{limit};
      this.deleted = null;
   }

   public void stop() {
      this.messages = List.of();
      this.next = 0;
      this.deleted = null;
   }

   public int waiting() {
      return this.messages.size() - this.next;
   }

   public void portion(int count) {
      for (int i = 0; i < count && this.waiting() > 0; i++) {
         this.cutNext();
      }
   }

   public void until(int count) {
      while (this.waiting() > 0 && this.lines.size() < count) {
         this.cutNext();
      }
   }

   private void cutNext() {
      S message = this.messages.get(this.next++);
      Integer gone = this.deleted == null ? null : this.deleted.get(message);
      int counts = gone == null ? this.room.length : gone + 1;

      for (L line : this.cut.apply(message)) {
         if (gone == null) {
            this.lines.add(line);
         }

         boolean full = false;

         for (int i = 0; i < counts; i++) {
            full |= --this.room[i] == 0;
         }

         if (full) {
            this.stop();
            return;
         }
      }

      if (this.waiting() == 0) {
         this.stop();
      }
   }

   public void added(int limit) {
      if (this.waiting() > 0) {
         int last = this.room.length - 1;
         this.room[last] = Math.min(this.room[last], limit - this.lines.size());
         if (this.room[last] <= 0) {
            this.stop();
         }
      }
   }

   public void deleted(Predicate<S> which) {
      boolean any = false;

      for (int i = this.next; i < this.messages.size(); i++) {
         S message = this.messages.get(i);
         if (which.test(message)) {
            if (this.deleted == null) {
               this.deleted = new IdentityHashMap<>();
            }

            any |= this.deleted.putIfAbsent(message, this.room.length - 1) == null;
         }
      }

      if (any) {
         this.room = Arrays.copyOf(this.room, this.room.length + 1);
         this.room[this.room.length - 1] = Integer.MAX_VALUE;
      }
   }
}
