package dev.aetheris.hud;

public enum Anchor {
   TOP_LEFT(0, 0),
   TOP_CENTER(1, 0),
   TOP_RIGHT(2, 0),
   MIDDLE_LEFT(0, 1),
   CENTER(1, 1),
   MIDDLE_RIGHT(2, 1),
   BOTTOM_LEFT(0, 2),
   BOTTOM_CENTER(1, 2),
   BOTTOM_RIGHT(2, 2);

   private static final Anchor[] VALUES = values();
   private final int col;
   private final int row;

   private Anchor(int col, int row) {
      this.col = col;
      this.row = row;
   }

   public float fx() {
      return this.col * 0.5F;
   }

   public float fy() {
      return this.row * 0.5F;
   }

   public static Anchor of(int col, int row) {
      return VALUES[row * 3 + col];
   }

   public static Anchor nearest(float x, float y, float screenW, float screenH) {
      int col = x < screenW / 3.0F ? 0 : (x > screenW * 2.0F / 3.0F ? 2 : 1);
      int row = y < screenH / 3.0F ? 0 : (y > screenH * 2.0F / 3.0F ? 2 : 1);
      return of(col, row);
   }
}
