package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.util.ArrayList;
import java.util.List;

final class RowList {
   private static final int GAP = 8;
   private List<Widgets.Widget> rows = new ArrayList<>();
   private int x;
   private int y;
   private int w;
   private int h;
   private float scroll;
   private float scrollTarget;
   private Widgets.Widget active;

   List<Widgets.Widget> rows() {
      return this.rows;
   }

   void set(List<Widgets.Widget> next, boolean keepScroll) {
      for (Widgets.Widget r : this.rows) {
         if (!next.contains(r)) {
            r.blur();
         }
      }

      this.rows = next;
      this.active = null;
      if (!keepScroll) {
         this.scroll = this.scrollTarget = 0.0F;
      }

      this.scroll = this.clamp(this.scroll);
      this.scrollTarget = this.clamp(this.scrollTarget);
   }

   void bounds(int x, int y, int w, int h) {
      this.x = x;
      this.y = y;
      this.w = w;
      this.h = h;
   }

   int contentHeight() {
      int total = 0;
      Widgets.Widget prev = null;

      for (Widgets.Widget r : this.rows) {
         if (r.isVisible()) {
            if (prev != null && r.grouped != prev.grouped) {
               total += r.grouped ? 2 : 8;
            }

            total += r.height();
            prev = r;
         }
      }

      return total;
   }

   private float clamp(float v) {
      return Math.max(0.0F, Math.min((float)Math.max(0, this.contentHeight() - this.h), v));
   }

   void layout() {
      int ry = this.y - Math.round(this.scroll);
      Widgets.Widget prev = null;

      for (Widgets.Widget r : this.rows) {
         if (r.isVisible()) {
            if (prev != null && r.grouped != prev.grouped) {
               ry += r.grouped ? 2 : 8;
            }

            r.place(this.x, ry, this.w);
            ry += r.height();
            prev = r;
         }
      }
   }

   void draw(Widgets.Ctx c, boolean pointerInside, int background) {
      Paint p = c.p;
      this.scrollTarget = this.clamp(this.scrollTarget);
      this.scroll = Anim.approach(this.scroll, this.scrollTarget, c.dt, 20.0F);
      if (Math.abs(this.scroll - this.scrollTarget) < 0.5F) {
         this.scroll = this.scrollTarget;
      }

      this.layout();
      p.pushClip(this.x - 2, this.y, this.w + 4, this.h);
      this.drawGroups(p);

      for (Widgets.Widget r : this.rows) {
         if (r.isVisible() && r.y + r.height() >= this.y && r.y <= this.y + this.h) {
            boolean hover = pointerInside
               && c.mouseY >= this.y
               && c.mouseY < this.y + this.h
               && r.contains(c.mouseX, c.mouseY)
               && (this.active == null || this.active == r);
            r.draw(c, hover);
         }
      }

      p.popClip();
      int overflow = this.contentHeight() - this.h;
      if (overflow > 0) {
         if (this.scroll > 1.0F) {
            p.gradient(this.x - 2, this.y, this.w + 4, 12.0F, background, background, background & 16777215, background & 16777215);
         }

         if (this.scroll < overflow - 1) {
            p.gradient(this.x - 2, this.y + this.h - 12, this.w + 4, 12.0F, background & 16777215, background & 16777215, background, background);
         }

         float bar = Math.max(24.0F, this.h * ((float)this.h / (this.h + overflow)));
         float by = this.y + (this.h - bar) * (this.scroll / overflow);
         p.round(this.x + this.w + 3, by, 3.0F, bar, 1.5F, Colors.alpha(-1, 0.18F));
      }
   }

   private void drawGroups(Paint p) {
      Widgets.Widget first = null;
      Widgets.Widget last = null;

      for (Widgets.Widget r : this.rows) {
         if (r.isVisible()) {
            if (r.grouped) {
               if (first == null) {
                  first = r;
               } else {
                  p.hline(r.x + 16, r.y, r.w - 32, 352321535);
               }

               last = r;
            } else if (first != null) {
               group(p, first, last);
               first = null;
            }
         }
      }

      if (first != null) {
         group(p, first, last);
      }
   }

   private static void group(Paint p, Widgets.Widget first, Widgets.Widget last) {
      int gh = last.y + last.height() - first.y;
      p.round(first.x, first.y, first.w, gh, 12.0F, -15394785);
      p.stroke(first.x, first.y, first.w, gh, 12.0F, 1.0F, 352321535);
   }

   boolean contains(int mx, int my) {
      return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
   }

   boolean mouseDown(int mx, int my, int button) {
      for (Widgets.Widget r : this.rows) {
         if (!this.contains(mx, my) || !r.contains(mx, my)) {
            r.blur();
         }
      }

      if (!this.contains(mx, my)) {
         return false;
      } else {
         this.layout();

         for (Widgets.Widget rx : this.rows) {
            if (rx.isVisible() && rx.contains(mx, my)) {
               if (rx.mouseDown(mx, my, button)) {
                  this.active = rx;
               }

               return true;
            }
         }

         return true;
      }
   }

   void mouseDrag(int mx, int my) {
      if (this.active != null) {
         this.active.mouseDrag(mx, my);
      }
   }

   void mouseUp() {
      if (this.active != null) {
         this.active.mouseUp();
         this.active = null;
      }
   }

   void wheel(int delta) {
      this.scrollTarget = this.clamp(this.scrollTarget - Integer.signum(delta) * 56);
   }

   boolean keyTyped(char ch, int key) {
      for (Widgets.Widget r : this.rows) {
         if (r.isCapturingKeys()) {
            r.keyTyped(ch, key);
            return true;
         }
      }

      return false;
   }

   void blurAll() {
      for (Widgets.Widget r : this.rows) {
         r.blur();
      }

      this.active = null;
   }

   Widgets.Widget find(String label) {
      for (Widgets.Widget r : this.rows) {
         if (r.isVisible() && label.equals(r.label())) {
            return r;
         }
      }

      return null;
   }
}
