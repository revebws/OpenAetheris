package dev.aetheris.mc189.input;

public final class LoneKey {
   private boolean alone;

   public static boolean isModifier(int key) {
      return switch (key) {
         case 29, 42, 54, 56, 157, 184 -> true;
         default -> false;
      };
   }

   public void pressed() {
      this.alone = true;
   }

   public void other() {
      this.alone = false;
   }

   public boolean released() {
      boolean was = this.alone;
      this.alone = false;
      return was;
   }
}
