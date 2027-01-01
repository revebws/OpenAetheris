package dev.aetheris.ui;

public final class KeyCodes {
   public static final int BACKSPACE = 14;
   public static final int UP = 200;
   public static final int LEFT = 203;
   public static final int RIGHT = 205;
   public static final int DOWN = 208;
   public static final int DELETE = 211;

   private KeyCodes() {
   }

   public static boolean isArrow(int key) {
      return key == 203 || key == 205 || key == 200 || key == 208;
   }
}
