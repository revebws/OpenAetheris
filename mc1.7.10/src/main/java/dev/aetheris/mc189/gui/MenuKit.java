package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.fixes.Outside;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_70106630;
import org.lwjgl.opengl.GL11;

public final class MenuKit {
   public static final int PRIMARY = 0;
   public static final int SECONDARY = 1;
   public static final int GHOST = 2;
   public static final int DANGER = 3;

   private MenuKit() {
   }

   public static void openFolder(File dir) {
      openFolder(dir, () -> {});
   }

   static void openFolder(File dir, Runnable failed) {
      Outside.folder(dir, () -> Minecraft.m_20213497().m_78135006(failed));
   }

   public static List<String> lines(Paint p, String text, float max) {
      List<String> out = new ArrayList<>();

      for (String para : text.split("\n", -1)) {
         String[] words = para.split(" ");
         StringBuilder line = new StringBuilder();

         for (String word : words) {
            String next = line.length() == 0 ? word : line + " " + word;
            if (line.length() > 0 && p.width(next, 12.5F, 0) > max) {
               out.add(line.toString());
               line = new StringBuilder(word);
            } else {
               line = new StringBuilder(next);
            }
         }

         out.add(line.toString());
      }

      return out;
   }

   public static float mcScale(Paint p, float size) {
      float s = p.scale();
      int px = Math.max(1, Math.round(size / 9.0F * s));
      return px / s;
   }

   public static float mcText(Paint p, String text, float x, float y, float size, int argb, boolean shadow) {
      p.flush();
      Minecraft mc = Minecraft.m_20213497();
      C_23014920 font = mc.f_21497584;
      float k = mcScale(p, size);
      float s = p.scale();
      x = Math.round((x + p.offsetX()) * s) / s - p.offsetX();
      y = Math.round((y + p.offsetY()) * s) / s - p.offsetY();
      boolean scissor = p.clipped();
      if (scissor) {
         float[] r = p.clipPixels();
         int x0 = Math.max(0, Math.round(r[0]));
         int y0 = Math.max(0, Math.round(r[1]));
         int x1 = Math.min(mc.f_31800787, Math.round(r[2]));
         int y1 = Math.min(mc.f_74192110, Math.round(r[3]));
         if (x1 <= x0 || y1 <= y0) {
            return font.m_09235706(text) * k;
         }

         GL11.glEnable(3089);
         GL11.glScissor(x0, mc.f_74192110 - y1, x1 - x0, y1 - y0);
      }

      GlStateManager.pushMatrix();
      GlStateManager.translate(x + p.offsetX(), y + p.offsetY(), 0.0F);
      GlStateManager.scale(k, k, 1.0F);
      int a = Math.round((argb >>> 24) * p.getAlpha());
      if (a > 3) {
         font.m_11445413(text, 0, 0, a << 24 | argb & 16777215, shadow);
      }

      GlStateManager.popMatrix();
      GlStateManager.enableBlend();
      if (scissor) {
         GL11.glDisable(3089);
      }

      return font.m_09235706(text) * k;
   }

   public static float mcWidth(String text, float size) {
      return Minecraft.m_20213497().f_21497584.m_09235706(text) * mcScale(Paint.get(), size);
   }

   public static int mcPixels(float max, float size) {
      return (int)(max / mcScale(Paint.get(), size));
   }

   public static String mcFit(String text, float max, float size) {
      C_23014920 font = Minecraft.m_20213497().f_21497584;
      int px = mcPixels(max, size);
      return font.m_09235706(text) <= px ? text : font.m_62332220(text, Math.max(0, px - font.m_09235706("..."))) + "...";
   }

   public static final class Btn {
      public float x;
      public float y;
      public float w;
      public float h = 34.0F;
      public String label;
      public String icon;
      public int kind;
      public boolean enabled = true;
      public boolean visible = true;
      public String tip;
      public Runnable action;
      public float ink;
      float hover;
      float press;

      public Btn(String label, String icon, int kind, Runnable action) {
         this.label = label;
         this.icon = icon;
         this.kind = kind;
         this.action = action;
      }

      public MenuKit.Btn at(float x, float y, float w, float h) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         return this;
      }

      public float natural(Paint p) {
         return this.label != null && !this.label.isEmpty() ? p.width(this.label, 12.5F, 1) + (this.icon == null ? 30 : 48) : this.h;
      }

      public boolean contains(int mx, int my) {
         return this.visible && mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
      }

      public void draw(Widgets.Ctx c) {
         if (this.visible) {
            Paint p = c.p;
            boolean over = this.enabled && this.contains(c.mouseX, c.mouseY);
            this.hover = Anim.approach(this.hover, over ? 1.0F : 0.0F, c.dt, 18.0F);
            this.press = Anim.approach(this.press, 0.0F, c.dt, 10.0F);
            int base;
            int hot;
            int fg;
            switch (this.kind) {
               case 0:
                  base = -9667073;
                  hot = -8285953;
                  fg = -1;
                  break;
               case 1:
               default:
                  base = -14670803;
                  hot = -14209994;
                  fg = -1512463;
                  break;
               case 2:
                  base = 16777215;
                  hot = -14209994;
                  fg = this.ink > 0.0F ? Colors.mix(-6511694, -14273460, this.ink) : -6511694;
                  break;
               case 3:
                  base = 871395704;
                  hot = 1441821048;
                  fg = -1019528;
            }

            float r = Math.min(9.0F, this.h / 2.0F);
            int fill = Colors.mix(Colors.mix(base, hot, this.hover), -1, this.press * 0.2F);
            if (!this.enabled) {
               fill = Colors.alpha(fill, 0.45F);
               fg = Colors.alpha(fg, 0.4F);
            }

            if (fill >>> 24 != 0) {
               p.round(this.x, this.y, this.w, this.h, r, fill);
            }

            if (this.kind == 1) {
               p.stroke(this.x, this.y, this.w, this.h, r, 1.0F, 620756991);
            }

            if (this.kind == 2 && this.hover > 0.01F) {
               fg = Colors.mix(fg, -1512463, this.hover);
            }

            float cy = this.y + this.h / 2.0F;
            if (this.label != null && !this.label.isEmpty()) {
               String text = p.fit(this.label, this.w - (this.icon == null ? 16 : 36), 12.5F, 1);
               float tw = p.width(text, 12.5F, 1) + (this.icon == null ? 0 : 20);
               float tx = this.x + (this.w - tw) / 2.0F;
               if (this.icon != null) {
                  p.icon(this.icon, tx + 7.0F, cy, 14.0F, fg);
                  tx += 20.0F;
               }

               p.text(text, tx, cy, 12.5F, 1, fg);
            } else {
               if (this.icon != null) {
                  p.icon(this.icon, this.x + this.w / 2.0F, cy, Math.min(17.0F, this.h * 0.5F), fg);
               }
            }
         }
      }

      public boolean click(int mx, int my, int button) {
         if (button == 0 && this.enabled && this.contains(mx, my)) {
            this.press = 1.0F;
            Minecraft.m_20213497().m_08508000().m_76360080(C_70106630.m_45291123(new C_22168528("gui.button.press"), 1.0F));
            if (this.action != null) {
               this.action.run();
            }

            return true;
         } else {
            return false;
         }
      }
   }

   public static final class Field {
      public float x;
      public float y;
      public float w;
      public float h = 34.0F;
      public String text = "";
      public String placeholder = "";
      public String icon;
      public int max = 256;
      public boolean focused;
      public boolean secret;
      public Consumer<String> onChange;
      public Runnable onEnter;
      private TextBox box;

      public Field(String placeholder, String icon) {
         this.placeholder = placeholder;
         this.icon = icon;
      }

      public MenuKit.Field at(float x, float y, float w, float h) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         return this;
      }

      public MenuKit.Field set(String value) {
         this.box().set(value);
         this.text = this.box.edit.text();
         return this;
      }

      private TextBox box() {
         if (this.box == null) {
            this.box = new TextBox(this.max);
         }

         this.box.secret = this.secret;
         return this.box;
      }

      public boolean contains(int mx, int my) {
         return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
      }

      private float textX() {
         return this.x + (this.icon == null ? 12 : 34);
      }

      public void draw(Widgets.Ctx c) {
         Paint p = c.p;
         float cy = this.y + this.h / 2.0F;
         p.round(this.x, this.y, this.w, this.h, 9.0F, -15789802);
         p.stroke(this.x, this.y, this.w, this.h, 9.0F, 1.0F, this.focused ? Colors.alpha(-9667073, 0.85F) : 620756991);
         if (this.icon != null) {
            p.icon(this.icon, this.x + 18.0F, cy, 14.0F, this.focused ? -6511694 : -9209206);
         }

         float room = this.w - (this.textX() - this.x) - 12.0F;
         if (this.text.isEmpty()) {
            p.text(p.fit(this.placeholder, room, 12.5F, 0), this.textX(), cy, 12.5F, 0, -9209206);
         }

         this.box().draw(c, this.textX(), cy, room, 12.5F, -1512463, this.focused);
      }

      public boolean mouseDown(Paint p, int mx, int my) {
         this.focused = this.contains(mx, my);
         if (this.focused) {
            this.box().press(mx);
         }

         return this.focused;
      }

      public boolean keyTyped(char ch, int key) {
         if (!this.focused) {
            return false;
         } else if (key == 1) {
            this.focused = false;
            return true;
         } else if (key != 28 && key != 156) {
            if (key == 15) {
               return false;
            } else {
               if (this.box().key(ch, key) == 2) {
                  this.text = this.box.edit.text();
                  if (this.onChange != null) {
                     this.onChange.accept(this.text);
                  }
               }

               return true;
            }
         } else {
            if (this.onEnter != null) {
               this.onEnter.run();
            }

            return true;
         }
      }
   }

   public static final class Modal {
      static final float ROW = 50.0F;
      static final float ROW_LEAST = 30.0F;
      public final String title;
      public String message;
      public final List<MenuKit.Field> fields = new ArrayList<>();
      public final List<String> fieldLabels = new ArrayList<>();
      public final List<MenuKit.Btn> choices = new ArrayList<>();
      public final List<String> choiceLabels = new ArrayList<>();
      public final List<MenuKit.Btn> buttons = new ArrayList<>();
      public Runnable onCancel;
      public Runnable onSubmit;
      public String error;
      float x;
      float y;
      float w = 440.0F;
      float h;
      private float row = 50.0F;
      private final long opened = System.nanoTime();

      public Modal(String title) {
         this.title = title;
      }

      public MenuKit.Field field(String label, String placeholder, String value) {
         MenuKit.Field f = new MenuKit.Field(placeholder, null);
         f.set(value);
         f.onEnter = () -> {
            if (this.onSubmit != null) {
               this.onSubmit.run();
            }
         };
         this.fields.add(f);
         this.fieldLabels.add(label);
         if (this.fields.size() == 1) {
            f.focused = true;
         }

         return f;
      }

      public MenuKit.Btn choice(String label, String value, Runnable cycle) {
         MenuKit.Btn b = new MenuKit.Btn(value, "chevrons-up-down", 1, cycle);
         this.choices.add(b);
         this.choiceLabels.add(label);
         return b;
      }

      public MenuKit.Btn button(String label, int kind, Runnable action) {
         MenuKit.Btn b = new MenuKit.Btn(label, null, kind, action);
         this.buttons.add(b);
         return b;
      }

      static float rowHeight(float rest, int rows, float room) {
         return rows == 0 ? 50.0F : Math.max(30.0F, Math.min(50.0F, (room - rest) / rows));
      }

      void layout(Paint p, int sw, int sh) {
         this.w = Math.min(460, sw - 40);
         float bodyH = 0.0F;
         if (this.message != null) {
            bodyH += MenuKit.lines(p, this.message, this.w - 48.0F).size() * 18 + 8;
         }

         bodyH += this.fields.size() * 62;
         if (this.error != null) {
            bodyH += 22.0F;
         }

         float rest = 64.0F + bodyH + 70.0F;
         this.row = rowHeight(rest, this.choices.size(), sh - 8);
         this.h = rest + this.choices.size() * this.row;
         this.x = (sw - this.w) / 2.0F;
         this.y = (sh - this.h) / 2.0F;
         float cy = this.y + 60.0F;
         if (this.message != null) {
            cy += MenuKit.lines(p, this.message, this.w - 48.0F).size() * 18 + 8;
         }

         for (MenuKit.Field f : this.fields) {
            f.at(this.x + 24.0F, cy + 20.0F, this.w - 48.0F, 34.0F);
            cy += 62.0F;
         }

         for (MenuKit.Btn b : this.choices) {
            float bh = Math.min(34.0F, this.row - 4.0F);
            b.at(this.x + this.w - 24.0F - 190.0F, cy + Math.min(4.0F, (this.row - bh) / 2.0F), 190.0F, bh);
            cy += this.row;
         }

         float bx = this.x + this.w - 24.0F;

         for (int i = this.buttons.size() - 1; i >= 0; i--) {
            MenuKit.Btn b = this.buttons.get(i);
            float bw = Math.max(96.0F, b.natural(p));
            bx -= bw;
            b.at(bx, this.y + this.h - 24.0F - 36.0F, bw, 36.0F);
            bx -= 10.0F;
         }
      }

      void draw(Widgets.Ctx c, int sw, int sh) {
         Paint p = c.p;
         this.layout(p, sw, sh);
         float t = Widgets.ease(Math.min(1.0F, (float)(c.now - this.opened) / 1.6E8F));
         p.rect(0.0F, 0.0F, sw, sh, Colors.alpha(-1728053248, t));
         float a = p.getAlpha();
         p.setAlpha(a * t);
         p.setOffset(0.0F, (1.0F - t) * 8.0F);
         p.shadow(this.x, this.y, this.w, this.h, 14.0F, 32.0F, -1711276032);
         p.round(this.x, this.y, this.w, this.h, 14.0F, -99873261);
         p.stroke(this.x, this.y, this.w, this.h, 14.0F, 1.0F, 620756991);
         p.text(p.fit(this.title, this.w - 48.0F, 16.0F, 1), this.x + 24.0F, this.y + 34.0F, 16.0F, 1, -1512463);
         float cy = this.y + 60.0F;
         if (this.message != null) {
            for (String line : MenuKit.lines(p, this.message, this.w - 48.0F)) {
               p.text(line, this.x + 24.0F, cy + 9.0F, 12.5F, 0, -6511694);
               cy += 18.0F;
            }

            cy += 8.0F;
         }

         for (int i = 0; i < this.fields.size(); i++) {
            p.text(this.fieldLabels.get(i), this.x + 24.0F, cy + 9.0F, 11.5F, 1, -6511694);
            this.fields.get(i).draw(c);
            cy += 62.0F;
         }

         for (int i = 0; i < this.choices.size(); i++) {
            MenuKit.Btn b = this.choices.get(i);
            p.text(this.choiceLabels.get(i), this.x + 24.0F, b.y + b.h / 2.0F, 12.5F, 0, -1512463);
            b.draw(c);
            cy += this.row;
         }

         if (this.error != null) {
            p.text(p.fit(this.error, this.w - 48.0F, 11.5F, 0), this.x + 24.0F, cy + 9.0F, 11.5F, 0, -1019528);
         }

         for (MenuKit.Btn b : this.buttons) {
            b.draw(c);
         }

         p.setOffset(0.0F, 0.0F);
         p.setAlpha(a);
      }

      boolean mouseDown(Paint p, int mx, int my, int button) {
         for (MenuKit.Field f : this.fields) {
            f.mouseDown(p, mx, my);
         }

         for (MenuKit.Btn b : this.choices) {
            if (b.click(mx, my, button)) {
               return true;
            }
         }

         for (MenuKit.Btn bx : this.buttons) {
            if (bx.click(mx, my, button)) {
               return true;
            }
         }

         return true;
      }

      boolean keyTyped(char ch, int key) {
         if (key == 15 && !this.fields.isEmpty()) {
            int i = 0;

            while (i < this.fields.size() && !this.fields.get(i).focused) {
               i++;
            }

            for (MenuKit.Field f : this.fields) {
               f.focused = false;
            }

            this.fields.get((i + 1) % this.fields.size()).focused = true;
            return true;
         } else {
            for (MenuKit.Field f : this.fields) {
               if (f.focused && key != 1 && f.keyTyped(ch, key)) {
                  return true;
               }
            }

            if (key == 1) {
               if (this.onCancel != null) {
                  this.onCancel.run();
               }

               return true;
            } else {
               if ((key == 28 || key == 156) && this.onSubmit != null) {
                  this.onSubmit.run();
               }

               return true;
            }
         }
      }
   }

   public static final class Scroll {
      public float x;
      public float y;
      public float w;
      public float h;
      public float content;
      public float offset;
      private float target;
      private boolean dragging;
      private float dragFrom;
      private float dragOffset;
      private float barHover;

      public void bounds(float x, float y, float w, float h) {
         this.x = x;
         this.y = y;
         this.w = w;
         this.h = h;
         this.clamp();
      }

      public float max() {
         return Math.max(0.0F, this.content - this.h);
      }

      private void clamp() {
         this.target = Math.max(0.0F, Math.min(this.max(), this.target));
         this.offset = Math.max(0.0F, Math.min(this.max(), this.offset));
      }

      public boolean contains(int mx, int my) {
         return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.h;
      }

      public void wheel(int delta) {
         this.target = this.target - Math.signum((float)delta) * 56.0F;
         this.clamp();
      }

      public void reveal(float top, float height) {
         if (top < this.target) {
            this.target = top;
         } else if (top + height > this.target + this.h) {
            this.target = top + height - this.h;
         }

         this.clamp();
      }

      public void toTop() {
         this.target = this.offset = 0.0F;
      }

      public void update(float dt) {
         this.clamp();
         this.offset = Anim.approach(this.offset, this.target, dt, 16.0F);
      }

      private float barH() {
         return Math.max(28.0F, this.h * this.h / Math.max(this.h, this.content));
      }

      private float barY() {
         float m = this.max();
         return m <= 0.0F ? this.y : this.y + (this.h - this.barH()) * (this.offset / m);
      }

      public void drawBar(Widgets.Ctx c) {
         if (!(this.max() <= 0.0F)) {
            boolean over = this.dragging
               || c.mouseX >= this.x + this.w - 10.0F && c.mouseX < this.x + this.w + 4.0F && c.mouseY >= this.y && c.mouseY < this.y + this.h;
            this.barHover = Anim.approach(this.barHover, over ? 1.0F : 0.0F, c.dt, 14.0F);
            float bw = 3.0F + 2.0F * this.barHover;
            c.p.round(this.x + this.w - bw - 2.0F, this.barY(), bw, this.barH(), bw / 2.0F, Colors.alpha(1627389951, 0.6F + 0.4F * this.barHover));
         }
      }

      public boolean mouseDown(int mx, int my) {
         if (!(this.max() <= 0.0F) && !(mx < this.x + this.w - 10.0F) && !(mx >= this.x + this.w + 4.0F) && !(my < this.y) && !(my >= this.y + this.h)) {
            this.dragging = true;
            this.dragFrom = my;
            float by = this.barY();
            if (my < by || my >= by + this.barH()) {
               this.target = this.offset = (my - this.y - this.barH() / 2.0F) / (this.h - this.barH()) * this.max();
               this.clamp();
            }

            this.dragOffset = this.offset;
            return true;
         } else {
            return false;
         }
      }

      public void mouseDrag(int my) {
         if (this.dragging) {
            this.target = this.offset = this.dragOffset + (my - this.dragFrom) * this.max() / Math.max(1.0F, this.h - this.barH());
            this.clamp();
         }
      }

      public void mouseUp() {
         this.dragging = false;
      }
   }
}
