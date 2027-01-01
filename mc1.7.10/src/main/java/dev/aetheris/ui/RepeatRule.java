package dev.aetheris.ui;

public final class RepeatRule {
   private static final int NONE = -1;
   private int down = -1;
   private boolean wrote;

   public void clicked() {
      this.down = -1;
   }

   public boolean ignores(boolean repeat, char c, int key, boolean writing) {
      if (!repeat) {
         this.down = key;
         this.wrote = writing;
         return false;
      } else {
         return key != this.down
            || (writing ? !this.wrote || key != 14 && key != 211 && key != 203 && key != 205 && (c < ' ' || c == 127) : !KeyCodes.isArrow(key));
      }
   }
}
