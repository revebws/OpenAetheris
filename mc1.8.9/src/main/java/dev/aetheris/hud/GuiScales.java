package dev.aetheris.hud;

public final class GuiScales {
   public static final double MAX_ADJUST = 0.5;
   private static final int MIN_WIDTH = 320;
   private static final int MIN_HEIGHT = 240;
   private static final double TINY = 1.0E-6;
   public static final int HOTBAR_WIDTH = 182;
   private static final int HOTBAR_HALF = 91;
   private static final int CROSSHAIR_BEFORE = 7;

   private GuiScales() {
   }

   public static int allowed(int wanted, int width, int height, boolean unicode) {
      int most = Math.min(width / 320, height / 240);
      int scale = Math.max(1, Math.min(wanted, most));
      return unicode && scale > 1 && scale % 2 != 0 ? scale - 1 : scale;
   }

   public static int allowed(GuiScales.Size size, int width, int height, boolean unicode) {
      return allowed(size.wanted, width, height, unicode);
   }

   public static int game(int guiScale, int width, int height, boolean unicode) {
      return allowed(guiScale == 0 ? Integer.MAX_VALUE : guiScale, width, height, unicode);
   }

   public static int[] around(int width, int height, int pictureWidth, int pictureHeight) {
      double larger = Math.min((double)pictureWidth / width, (double)pictureHeight / height);
      return new int[]{around(width, pictureWidth / larger), around(height, pictureHeight / larger)};
   }

   private static int around(int side, double wanted) {
      return wanted - side < side / 200.0 ? side : (int)Math.round(wanted);
   }

   public static double factor(double adjustment) {
      return Double.isNaN(adjustment) ? 1.0 : Math.pow(2.0, 2.0 * Math.max(-0.5, Math.min(0.5, adjustment)));
   }

   public static double adjustment(double factor) {
      return Math.log(factor) / Math.log(2.0) / 2.0;
   }

   public static double clean(double scale) {
      double whole = Math.rint(scale);
      return Math.abs(scale - whole) < 1.0E-6 ? whole : scale;
   }

   public static double fitting(double scale, int least, int pixels, int units) {
      return Math.min(scale, Math.max((double)least, (double)pixels / units));
   }

   private static boolean whole(double scale) {
      return scale == Math.rint(scale);
   }

   public static int units(int pixels, double scale) {
      return (int)Math.ceil(pixels / scale - 1.0E-6);
   }

   public static int unitAt(int pixel, double scale) {
      return (int)Math.floor((pixel + 0.5) / scale);
   }

   public static double inward(double scale) {
      return whole(scale) ? 0.0 : 0.015625;
   }

   public static double hotbarMiddle(int width, double scale) {
      double half = 91.0 * scale;
      return whole(scale) ? units(width, scale) / 2 * scale : Math.rint(width / 2.0 - half) + half;
   }

   public static double hotbarBottom(int height, double scale) {
      return whole(scale) ? units(height, scale) * scale : height;
   }

   public static double crosshair(int pixels, double scale) {
      return whole(scale) ? (units(pixels, scale) / 2 - 7) * scale : Math.rint(pixels + scale) / 2.0 - 7.5 * scale;
   }

   public static enum Size {
      SMALL("Small", 1),
      MEDIUM("Medium", 2),
      LARGE("Large", 3),
      AUTO("Auto", Integer.MAX_VALUE);

      private final String label;
      private final int wanted;

      private Size(String label, int wanted) {
         this.label = label;
         this.wanted = wanted;
      }

      public static GuiScales.Size of(int guiScale) {
         return guiScale >= 0 && guiScale != 1 ? (guiScale == 2 ? MEDIUM : (guiScale == 3 ? LARGE : AUTO)) : SMALL;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
