package dev.aetheris.ui;

import java.util.function.IntPredicate;

public final class TextEdit {
   private final int max;
   private final IntPredicate allowed;
   private String text = "";
   private int caret;
   private int anchor;

   public TextEdit(int max, IntPredicate allowed) {
      this.max = max;
      this.allowed = allowed;
   }

   public String text() {
      return this.text;
   }

   public int caret() {
      return this.caret;
   }

   public int from() {
      return Math.min(this.caret, this.anchor);
   }

   public int to() {
      return Math.max(this.caret, this.anchor);
   }

   public boolean selecting() {
      return this.caret != this.anchor;
   }

   public String selection() {
      return this.text.substring(this.from(), this.to());
   }

   public void set(String value) {
      this.text = value == null ? "" : (value.length() > this.max ? value.substring(0, this.max) : value);
      this.caret = this.anchor = this.text.length();
   }

   public void selectAll() {
      this.anchor = 0;
      this.caret = this.text.length();
   }

   public void selectWord(int at) {
      at = Math.max(0, Math.min(at, this.text.length()));
      if (!this.text.isEmpty()) {
         boolean space = this.text.charAt(Math.min(at, this.text.length() - 1)) == ' ';
         int from = at;
         int to = at;

         while (from > 0 && this.text.charAt(from - 1) == ' ' == space) {
            from--;
         }

         while (to < this.text.length() && this.text.charAt(to) == ' ' == space) {
            to++;
         }

         this.anchor = from;
         this.caret = to;
      }
   }

   public void place(int at, boolean extend) {
      this.caret = Math.max(0, Math.min(at, this.text.length()));
      if (this.caret > 0 && this.caret < this.text.length() && Character.isSurrogatePair(this.text.charAt(this.caret - 1), this.text.charAt(this.caret))) {
         this.caret--;
      }

      if (!extend) {
         this.anchor = this.caret;
      }
   }

   public void move(boolean right, boolean word, boolean extend) {
      if (!extend && !word && this.selecting()) {
         this.place(right ? this.to() : this.from(), false);
      } else {
         this.place(this.step(right, word), extend);
      }
   }

   public boolean erase(boolean right, boolean word) {
      if (!this.selecting()) {
         this.anchor = this.step(right, word);
      }

      if (!this.selecting()) {
         return false;
      } else {
         int from = this.from();
         this.text = this.text.substring(0, from) + this.text.substring(this.to());
         this.caret = this.anchor = from;
         return true;
      }
   }

   public boolean type(String s) {
      int room = this.max - this.text.length() + this.to() - this.from();
      StringBuilder b = new StringBuilder();

      for (int i = 0; i < s.length() && b.length() < room; i++) {
         if (this.allowed.test(s.charAt(i))) {
            b.append(s.charAt(i));
         }
      }

      if (b.length() == 0) {
         return false;
      } else {
         String before = this.text;
         int from = this.from();
         this.text = this.text.substring(0, from) + b + this.text.substring(this.to());
         this.caret = this.anchor = from + b.length();
         return !this.text.equals(before);
      }
   }

   private int step(boolean right, boolean word) {
      int i = this.caret;
      int end = right ? this.text.length() : 0;
      if (i == end) {
         return i;
      } else if (!word) {
         i += right ? 1 : -1;
         boolean inPair = i > 0 && i < this.text.length() && Character.isSurrogatePair(this.text.charAt(i - 1), this.text.charAt(i));
         return inPair ? i + (right ? 1 : -1) : i;
      } else {
         if (right) {
            while (i < end && this.text.charAt(i) != ' ') {
               i++;
            }

            while (i < end && this.text.charAt(i) == ' ') {
               i++;
            }
         } else {
            while (i > 0 && this.text.charAt(i - 1) == ' ') {
               i--;
            }

            while (i > 0 && this.text.charAt(i - 1) != ' ') {
               i--;
            }
         }

         return i;
      }
   }
}
