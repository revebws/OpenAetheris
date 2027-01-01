package dev.aetheris.hud;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class ElementList {
   public static final int WIDTH = 230;
   public static final int ROW = 30;
   private static final int BORDER = 4;
   private static final int NOTCH = 3;
   private final List<ElementList.Row> rows = new ArrayList<>();
   private int x;
   private int y;
   private int room = 1;
   private int first;

   public void place(int left, int top, int bottom) {
      this.x = left;
      this.y = top;
      this.room = Math.max(1, (bottom - top) / 30);
      this.scroll(0);
   }

   public void open(List<HudModule> modules) {
      this.close();

      for (HudModule m : modules) {
         if (m.isHudListed()) {
            this.rows.add(new ElementList.Row(m));
         }
      }

      this.rows.sort(Comparator.comparing(row -> row.module.getName(), String.CASE_INSENSITIVE_ORDER));
   }

   public void close() {
      this.rows.clear();
      this.first = 0;
   }

   public boolean isOpen() {
      return !this.rows.isEmpty();
   }

   public int x() {
      return this.x;
   }

   public int y() {
      return this.y;
   }

   public int height() {
      return this.shown().size() * 30 + 8;
   }

   public List<ElementList.Row> shown() {
      return this.rows.subList(this.first, Math.min(this.rows.size(), this.first + this.room));
   }

   public float rowY(int i) {
      return this.y + 4 + i * 30 + 15.0F;
   }

   public float[] bar() {
      int n = this.shown().size();
      if (n >= this.rows.size()) {
         return null;
      } else {
         float track = this.height() - 12;
         float bar = Math.max(24.0F, track * n / this.rows.size());
         return new float[]{6.0F + (track - bar) * this.first / (this.rows.size() - n), bar};
      }
   }

   public boolean contains(int mx, int my) {
      return this.isOpen() && mx >= this.x && mx < this.x + 230 && my >= this.y && my < this.y + this.height();
   }

   public ElementList.Row at(int mx, int my) {
      int i = Math.floorDiv(my - this.y - 4, 30);
      return this.contains(mx, my) && i >= 0 && i < this.shown().size() ? this.shown().get(i) : null;
   }

   public void wheel(int notches) {
      this.scroll(-Integer.signum(notches) * 3);
   }

   private void scroll(int by) {
      this.first = Math.max(0, Math.min(this.rows.size() - this.room, this.first + by));
   }

   public int[] point(HudModule m) {
      for (int i = 0; i < this.rows.size(); i++) {
         if (this.rows.get(i).module == m) {
            this.scroll(i < this.first ? i - this.first : Math.max(0, i - this.first - this.room + 1));
            return new int[]{this.x + 115, Math.round(this.rowY(i - this.first))};
         }
      }

      return null;
   }

   public static final class Row {
      public final HudModule module;
      public float on;
      public float hover;

      private Row(HudModule module) {
         this.module = module;
         this.on = module.isHudEnabled() ? 1.0F : 0.0F;
      }
   }
}
