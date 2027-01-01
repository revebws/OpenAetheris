package dev.aetheris.module;

public enum RepeatCount {
   ROUND_X("(x", ")"),
   ROUND("(", ")"),
   SQUARE_X("[x", "]"),
   SQUARE("[", "]"),
   CURLY_X("{x", "}"),
   CURLY("{", "}"),
   PLAIN("x", "");

   private final String before;
   private final String after;

   private RepeatCount(String before, String after) {
      this.before = before;
      this.after = after;
   }

   public String of(int count) {
      return this.before + count + this.after;
   }

   @Override
   public String toString() {
      return this.of(2);
   }
}
