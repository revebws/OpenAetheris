package dev.aetheris.ui;

import dev.aetheris.core.setting.Setting;

public final class ResetArrow {
   public static final int ROOM = 22;
   private static final int REACH = 9;
   private final Setting<?> setting;
   private float x;
   private float y;
   public float hover;

   public ResetArrow(Setting<?> setting) {
      this.setting = setting;
   }

   public boolean isFor(Setting<?> other) {
      return this.setting == other;
   }

   public boolean isShown() {
      return !this.setting.isDefault();
   }

   public void place(float atX, float atY) {
      this.x = atX;
      this.y = atY;
   }

   public float x() {
      return this.x;
   }

   public float y() {
      return this.y;
   }

   public boolean contains(float px, float py) {
      return this.isShown() && Math.abs(px - this.x) <= 9.0F && Math.abs(py - this.y) <= 9.0F;
   }

   public void reset() {
      this.setting.reset();
   }
}
