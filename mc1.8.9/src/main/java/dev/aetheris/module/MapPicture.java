package dev.aetheris.module;

public final class MapPicture {
   public static final String ID = "maps";
   public static final String NAME = "Show maps";
   public static final String DESCRIPTION = "Shows the picture of a filled map in its tooltip.";
   public static final int SIZE = 128;

   private MapPicture() {
   }

   public static int lines(int lineHeight) {
      return (128 + lineHeight - 1) / lineHeight;
   }

   public static String blank(int spaceWidth) {
      int space = Math.max(1, spaceWidth);
      return " ".repeat((128 + space - 1) / space);
   }
}
