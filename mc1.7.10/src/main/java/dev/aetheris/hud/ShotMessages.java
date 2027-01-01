package dev.aetheris.hud;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

public final class ShotMessages<M> {
   private final M notYet;
   private Supplier<M> next;
   private boolean saying;

   public ShotMessages(M notYet) {
      this.notYet = notYet;
   }

   public M take(boolean inSight, Supplier<M> shot) {
      if (this.next == null) {
         if (!inSight) {
            return shot.get();
         }

         this.next = shot;
      }

      return this.notYet;
   }

   public void print(M message, Runnable printer) {
      if (message != this.notYet) {
         this.say(printer);
      }
   }

   public boolean waiting() {
      return this.next != null;
   }

   public void frameDrawn(Consumer<M> printer) {
      if (this.next != null) {
         Supplier<M> shot = this.next;
         this.next = null;
         M message = shot.get();
         this.say(() -> printer.accept(message));
      }
   }

   public void say(Runnable printer) {
      this.saying = true;

      try {
         printer.run();
      } finally {
         this.saying = false;
      }
   }

   public boolean saying() {
      return this.saying;
   }

   public static <T> int without(List<T> lines, Predicate<T> out, int below, List<T> rest) {
      int left = below;

      for (int i = 0; i < lines.size(); i++) {
         T line = lines.get(i);
         if (!out.test(line)) {
            rest.add(line);
         } else if (i < below) {
            left--;
         }
      }

      return left;
   }
}
