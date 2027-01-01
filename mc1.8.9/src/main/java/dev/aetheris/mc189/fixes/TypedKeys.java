package dev.aetheris.mc189.fixes;

public final class TypedKeys {
   public static final int UNKNOWN = 256;

   private TypedKeys() {
   }

   public static boolean textOnly(boolean down, char character) {
      return !down && character >= ' ' && character != 127;
   }

   public static int shortcut(int eventKey, int code) {
      return eventKey == 0 && code != 0 ? code + 256 : code;
   }

   public static boolean unknownReleased(int code, boolean down) {
      return code == 256 && !down;
   }
}
