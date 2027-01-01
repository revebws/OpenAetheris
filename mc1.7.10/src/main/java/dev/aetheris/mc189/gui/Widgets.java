package dev.aetheris.mc189.gui;

import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.CellsSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.core.setting.TextSetting;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.gui.gfx.Colors;
import dev.aetheris.mc189.gui.gfx.Paint;
import dev.aetheris.mc189.input.InputMethod;
import dev.aetheris.ui.ResetArrow;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.IntPredicate;
import java.util.function.Supplier;
import net.minecraft.unmapped.C_76792751;
import org.lwjgl.input.Keyboard;

public final class Widgets {
   static final int WRAP = 15;
   static Set<String> shortened;

   private Widgets() {
   }

   static float approach(float current, float target, float dt, float speed) {
      return Anim.approach(current, target, dt, speed);
   }

   static float labels(Widgets.Ctx c, Widgets.Widget r, String name, String description, float right) {
      return labels(c, r, name, description, right, r.height());
   }

   static float labels(Widgets.Ctx c, Widgets.Widget r, String name, String description, float right, int head) {
      Paint p = c.p;
      float maxW = right - (r.x + 16) - 12.0F;
      if (description != null && !description.isEmpty()) {
         r.drawName(c, name, r.y + 19, maxW);
         String[] lines = r.descriptionLines(p, description, maxW, 3);
         gather(description, lines);

         for (int i = 0; i < lines.length; i++) {
            p.text(lines[i], r.x + 16, r.y + 37 + i * 15, 11.5F, 0, -9209206);
         }

         r.wrapped = (lines.length - 1) * 15;
         return r.y + 19;
      } else {
         r.wrapped = 0;
         r.drawName(c, name, r.y + head / 2.0F, maxW);
         return r.y + head / 2.0F;
      }
   }

   public static void gatherShortened(Set<String> into) {
      shortened = into;
   }

   static String[] wrap(Paint p, String text, float room, float size) {
      return wrap(p, text, room, size, 2);
   }

   static String[] wrap(Paint p, String text, float room, float size, int most) {
      List<String> lines = new ArrayList<>(most);
      String left = text;

      while (lines.size() < most - 1 && p.width(left, size, 0) > room) {
         int cut = left.length();

         while (cut > 0 && p.width(left.substring(0, cut), size, 0) > room) {
            cut = left.lastIndexOf(32, cut - 1);
         }

         if (cut <= 0) {
            break;
         }

         lines.add(left.substring(0, cut));
         left = left.substring(cut + 1);
      }

      lines.add(p.fit(left, room, size, 0));
      return lines.toArray(new String[0]);
   }

   static void gather(String text, String[] lines) {
      if (shortened != null && !text.endsWith(lines[lines.length - 1])) {
         shortened.add(text);
      }
   }

   static int rowHeight(String description) {
      return description != null && !description.isEmpty() ? 56 : 46;
   }

   static void hoverWash(Widgets.Ctx c, Widgets.Widget r, boolean hovered) {
      r.hover = approach(r.hover, hovered ? 1.0F : 0.0F, c.dt, 18.0F);
      if (r.hover > 0.01F) {
         c.p.round(r.x + 4, r.y + 3, r.w - 8, r.height() - 6, 9.0F, Colors.alpha(201326591, r.hover));
      }
   }

   static void drawSwitch(Paint p, float x, float y, float on, float hover) {
      int track = Colors.mix(Colors.mix(-13881030, -13222842, hover), -9667073, on);
      p.round(x, y, 34.0F, 20.0F, 10.0F, track);
      float kx = x + 2.0F + 14.0F * ease(on);
      p.shadow(kx, y + 2.0F, 16.0F, 16.0F, 8.0F, 3.0F, 1073741824);
      p.circle(kx + 8.0F, y + 10.0F, 8.0F, -657414);
   }

   static float ease(float t) {
      float u = 1.0F - t;
      return 1.0F - u * u * u;
   }

   public static Widgets.Widget forSetting(Setting<?> setting) {
      Widgets.Widget row = create(setting);
      row.visible = setting::isVisible;
      return row;
   }

   public static Widgets.Widget resettable(Setting<?> setting) {
      return forSetting(setting).resettable(setting);
   }

   private static Widgets.Widget create(Setting<?> setting) {
      if (setting instanceof BooleanSetting b) {
         return new Widgets.Toggle(b.getName(), b.getDescription(), b::get, b::set);
      } else if (setting instanceof SliderSetting) {
         return new Widgets.Slider((SliderSetting)setting);
      } else if (setting instanceof EnumSetting) {
         return choice((EnumSetting<?>)setting);
      } else if (setting instanceof ColorSetting) {
         return new Widgets.Colour((ColorSetting)setting);
      } else if (setting instanceof KeySetting) {
         return new Widgets.Key((KeySetting)setting);
      } else if (setting instanceof TextSetting) {
         return new Widgets.Text((TextSetting)setting);
      } else if (setting instanceof CellsSetting) {
         return new Widgets.Cells((CellsSetting)setting);
      } else {
         throw new IllegalArgumentException("No widget for " + setting.getClass());
      }
   }

   private static <E extends Enum<E>> Widgets.Widget choice(EnumSetting<E> s) {
      return new Widgets.Choice<>(s);
   }

   public static final class Button extends Widgets.Widget {
      private final String name;
      private final String description;
      private final String action;
      private final String icon;
      private final boolean primary;
      private final Runnable run;
      private Supplier<String> live;
      private BooleanSupplier usable = () -> true;
      private float press;
      private boolean confirm;
      private long armedUntil;

      public Button(String name, String description, String action, String icon, boolean primary, Runnable run) {
         this.name = name;
         this.description = description;
         this.action = action;
         this.icon = icon;
         this.primary = primary;
         this.run = run;
      }

      Widgets.Button describe(Supplier<String> text) {
         this.live = text;
         return this;
      }

      Widgets.Button usableWhen(BooleanSupplier condition) {
         this.usable = condition;
         return this;
      }

      Widgets.Button confirm() {
         this.confirm = true;
         return this;
      }

      @Override
      public String label() {
         return this.name;
      }

      @Override
      public int height() {
         return this.wrapped + Widgets.rowHeight(this.live == null ? this.description : this.live.get());
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered);
         this.press = Widgets.approach(this.press, 0.0F, c.dt, 10.0F);
         boolean armed = c.now < this.armedUntil;
         String action = armed ? "Click again" : this.action;
         float tw = p.width(action, 12.5F, 1);
         float bw = tw + (this.icon == null ? 28 : 46);
         float bx = this.x + this.w - 16 - bw;
         float cy = this.y + this.height() / 2.0F;
         Widgets.labels(c, this, this.name, this.live == null ? this.description : this.live.get(), bx);
         int base = this.primary ? -9667073 : -14670803;
         int hot = this.primary ? -8285953 : -14209994;
         boolean on = this.usable.getAsBoolean();
         p.round(bx, cy - 15.0F, bw, 30.0F, 9.0F, on ? Colors.mix(Colors.mix(base, hot, this.hover), -1, this.press * 0.25F) : Colors.alpha(base, 0.45F));
         if (!this.primary) {
            p.stroke(bx, cy - 15.0F, bw, 30.0F, 9.0F, 1.0F, 620756991);
         }

         int fg = armed ? -1019528 : (this.primary ? -1 : -1512463);
         fg = on ? fg : Colors.alpha(fg, 0.4F);
         float tx = bx + 14.0F;
         if (this.icon != null) {
            p.icon(this.icon, tx + 7.0F, cy, 14.0F, fg);
            tx += 20.0F;
         }

         p.text(action, tx, cy, 12.5F, 1, fg);
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0 && this.usable.getAsBoolean()) {
            this.press = 1.0F;
            long now = System.nanoTime();
            if (this.confirm && now >= this.armedUntil) {
               this.armedUntil = now + 3000000000L;
               return true;
            } else {
               this.armedUntil = 0L;
               this.run.run();
               return true;
            }
         } else {
            return false;
         }
      }

      @Override
      public void blur() {
         this.armedUntil = 0L;
      }
   }

   public static final class Cells extends Widgets.Widget {
      private static final int CELL = 14;
      private static final int SLOT = 24;
      private static final int CLEAR = 64;
      private final CellsSetting s;
      private boolean painting;
      private boolean paint;
      private int lastX;
      private int lastY;
      private float clearHover;

      public Cells(CellsSetting s) {
         this.s = s;
      }

      @Override
      public String label() {
         return this.s.getName();
      }

      private boolean slots() {
         return this.s.rows() == 1;
      }

      private int size() {
         return this.slots() ? 24 : 14;
      }

      private int head() {
         return this.wrapped + Widgets.rowHeight(this.s.getDescription());
      }

      @Override
      public int height() {
         return this.slots() ? this.head() : this.head() + this.s.rows() * 14 + 14;
      }

      private float left() {
         return this.slots() ? this.x + this.w - 16 - this.s.columns() * 24 : this.x + 16;
      }

      private float top() {
         return this.slots() ? this.y + this.height() / 2.0F - 12.0F : this.y + this.head();
      }

      public int[] cellPoint(int cx, int cy) {
         return new int[]{Math.round(this.left() + (cx + 0.5F) * this.size()), Math.round(this.top() + (cy + 0.5F) * this.size())};
      }

      public int[] clearPoint() {
         return new int[]{Math.round(this.clearX() + 32.0F), Math.round(this.top() + 15.0F)};
      }

      private float clearX() {
         return this.left() + this.s.columns() * 14 + 16.0F;
      }

      private boolean overClear(int mx, int my) {
         return !this.slots() && mx >= this.clearX() && mx < this.clearX() + 64.0F && my >= this.top() && my < this.top() + 30.0F;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered && this.slots());
         float x0 = this.left();
         float y0 = this.top();
         int size = this.size();
         Widgets.labels(c, this, this.s.getName(), this.s.getDescription(), this.slots() ? x0 : this.x + this.w - 16, this.head());
         if (!this.slots()) {
            p.round(x0 - 3.0F, y0 - 3.0F, this.s.columns() * size + 6, this.s.rows() * size + 6, 6.0F, -15460580);
         }

         int overX = (int)Math.floor((c.mouseX - x0) / size);
         int overY = (int)Math.floor((c.mouseY - y0) / size);

         for (int cy = 0; cy < this.s.rows(); cy++) {
            for (int cx = 0; cx < this.s.columns(); cx++) {
               boolean on = this.s.get(cx, cy);
               boolean over = hovered && cx == overX && cy == overY;
               boolean lighter = this.slots() || cx == this.s.columns() / 2 || cy == this.s.rows() / 2;
               int fill = on ? (over ? -8285953 : -9667073) : (over ? -12959412 : (lighter ? -13946566 : -14670805));
               float gap = this.slots() ? 2.0F : 1.0F;
               p.round(x0 + cx * size + gap, y0 + cy * size + gap, size - gap * 2.0F, size - gap * 2.0F, this.slots() ? 6.0F : 2.0F, fill);
               if (this.slots()) {
                  String number = Integer.toString(cx + 1);
                  p.text(number, x0 + (cx + 0.5F) * size - p.width(number, 11.5F, 1) / 2.0F, y0 + size / 2.0F, 11.5F, 1, on ? -1 : -6511694);
               }
            }
         }

         if (!this.slots()) {
            this.clearHover = Widgets.approach(this.clearHover, this.overClear(c.mouseX, c.mouseY) ? 1.0F : 0.0F, c.dt, 18.0F);
            p.round(this.clearX(), y0, 64.0F, 30.0F, 9.0F, Colors.mix(-14670803, -14209994, this.clearHover));
            p.stroke(this.clearX(), y0, 64.0F, 30.0F, 9.0F, 1.0F, 620756991);
            p.text(
               "Clear",
               this.clearX() + (64.0F - p.width("Clear", 12.5F, 1)) / 2.0F,
               y0 + 15.0F,
               12.5F,
               1,
               this.s.isEmpty() ? Colors.alpha(-1512463, 0.4F) : -1512463
            );
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button > 1) {
            return false;
         } else if (this.overClear(mx, my)) {
            this.s.clear();
            return true;
         } else {
            int cx = (int)Math.floor((mx - this.left()) / this.size());
            int cy = (int)Math.floor((my - this.top()) / this.size());
            if (cx >= 0 && cx < this.s.columns() && cy >= 0 && cy < this.s.rows()) {
               this.paint = button == 0 && !this.s.get(cx, cy);
               this.painting = true;
               this.s.set(cx, cy, this.paint);
               this.lastX = cx;
               this.lastY = cy;
               return true;
            } else {
               return false;
            }
         }
      }

      @Override
      public void mouseDrag(int mx, int my) {
         if (this.painting) {
            int cx = (int)Math.floor((mx - this.left()) / this.size());
            int cy = (int)Math.floor((my - this.top()) / this.size());
            int steps = Math.max(1, Math.max(Math.abs(cx - this.lastX), Math.abs(cy - this.lastY)));

            for (int i = 1; i <= steps; i++) {
               this.s
                  .set(
                     Math.round(this.lastX + (float)((cx - this.lastX) * i) / steps),
                     Math.round(this.lastY + (float)((cy - this.lastY) * i) / steps),
                     this.paint
                  );
            }

            this.lastX = cx;
            this.lastY = cy;
         }
      }

      @Override
      public void mouseUp() {
         this.painting = false;
      }
   }

   public static final class Choice<E extends Enum<E>> extends Widgets.Dropdown {
      private final EnumSetting<E> s;
      private float indicator = -1.0F;

      public Choice(EnumSetting<E> s) {
         this.s = s;
      }

      @Override
      public String label() {
         return this.s.getName();
      }

      @Override
      public int height() {
         return this.wrapped + Widgets.rowHeight(this.described(this.s));
      }

      private float segmentsWidth(Paint p) {
         float total = 0.0F;

         for (E e : this.s.getValues()) {
            total += p.width(e.toString(), 12.0F, 1) + 22.0F;
         }

         return total + 4.0F;
      }

      private boolean segmented(Paint p) {
         return this.s.getValues().length <= 4 && this.segmentsWidth(p) <= Math.min(this.w * 0.55F, 340.0F);
      }

      private Paint paint() {
         return Paint.get();
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered);
         float cy = this.y + this.height() / 2.0F;
         E[] values = this.s.getValues();
         int index = this.s.get().ordinal();
         if (this.segmented(p)) {
            float sw = this.segmentsWidth(p);
            float sx = this.x + this.w - 16 - sw;
            Widgets.labels(c, this, this.s.getName(), this.described(this.s), sx);
            p.round(sx, cy - 14.0F, sw, 28.0F, 9.0F, -15789802);
            p.stroke(sx, cy - 14.0F, sw, 28.0F, 9.0F, 1.0F, 352321535);
            float at = sx + 2.0F;
            float target = 0.0F;
            float targetW = 0.0F;

            for (int i = 0; i < values.length; i++) {
               float tw = p.width(values[i].toString(), 12.0F, 1) + 22.0F;
               if (i == index) {
                  target = at;
                  targetW = tw;
               }

               at += tw;
            }

            this.indicator = this.indicator < 0.0F ? target : Widgets.approach(this.indicator, target, c.dt, 18.0F);
            p.round(this.indicator, cy - 12.0F, targetW, 24.0F, 7.0F, -14209994);
            at = sx + 2.0F;

            for (int i = 0; i < values.length; i++) {
               String t = values[i].toString();
               float tw = p.width(t, 12.0F, 1) + 22.0F;
               p.textCentre(t, at + tw / 2.0F, cy, 12.0F, 1, i == index ? -1512463 : -6511694);
               at += tw;
            }

            this.selX0 = sx;
            this.selX1 = sx + sw;
         } else {
            Widgets.labels(c, this, this.s.getName(), this.described(this.s), this.drawSelect(p, values[index].toString(), cy, 120.0F, -1512463));
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         E[] values = this.s.getValues();
         if (button == 0 && mx >= this.selX0 && mx < this.selX1) {
            Paint p = this.paint();
            if (this.segmented(p)) {
               float at = this.selX0 + 2.0F;

               for (E e : values) {
                  float tw = p.width(e.toString(), 12.0F, 1) + 22.0F;
                  if (mx < at + tw) {
                     this.s.set(e);
                     return true;
                  }

                  at += tw;
               }

               return true;
            } else {
               this.open = true;
               return true;
            }
         } else if (button == 0) {
            this.s.cycle(1);
            return true;
         } else if (button == 1) {
            this.s.cycle(-1);
            return true;
         } else {
            return false;
         }
      }

      @Override
      String[] items() {
         E[] values = this.s.getValues();
         String[] items = new String[values.length];

         for (int i = 0; i < values.length; i++) {
            items[i] = values[i].toString();
         }

         return items;
      }

      @Override
      int selected() {
         return this.s.get().ordinal();
      }

      @Override
      void pick(int i) {
         this.s.set(this.s.getValues()[i]);
      }

      @Override
      void adjust(int direction) {
         this.s.cycle(direction);
      }
   }

   public static final class Colour extends Widgets.Widget {
      private static final int[] PRESETS = new int[]{-1, -9667073, -1019528, -679331, -863125, -8660849, -9652481, -5075713, -16777216, -7695972};
      private static final int PICKER = 132;
      private static final int RAINBOW = 34;
      private final ColorSetting s;
      private boolean expanded;
      private float open;
      private int dragging;
      private float hue = -1.0F;
      private float sat;
      private float rainbow;
      private int speed = 25;

      public Colour(ColorSetting s) {
         this.s = s;
         this.rainbow = s.isRainbow() ? 1.0F : 0.0F;
      }

      @Override
      public String label() {
         return this.s.getName();
      }

      @Override
      void wasReset() {
         this.hue = -1.0F;
         this.syncHsv();
      }

      public boolean isExpanded() {
         return this.expanded;
      }

      private int head() {
         return this.wrapped + Widgets.rowHeight(this.s.getDescription());
      }

      @Override
      public int height() {
         return this.head() + Math.round((132 + (this.s.canRainbow() ? 34 : 0)) * Widgets.ease(this.open));
      }

      public int[] headerPoint() {
         return new int[]{this.x + this.w / 3, this.y + this.head() / 2};
      }

      private float svX() {
         return this.x + 16;
      }

      private float svY() {
         return this.y + this.head() + 6;
      }

      private float svW() {
         return Math.min(240.0F, this.w * 0.45F);
      }

      private float svH() {
         return 112.0F;
      }

      private float hueX() {
         return this.svX() + this.svW() + 14.0F;
      }

      private float alphaX() {
         return this.hueX() + 26.0F;
      }

      public int[] svPoint(double saturation, double value) {
         return new int[]{Math.round(this.svX() + (float)saturation * this.svW()), Math.round(this.svY() + (1.0F - (float)value) * this.svH())};
      }

      public int[] huePoint(double fraction) {
         return new int[]{Math.round(this.hueX() + 7.0F), Math.round(this.svY() + (float)fraction * this.svH())};
      }

      public int[] alphaPoint(double fraction) {
         return new int[]{Math.round(this.alphaX() + 7.0F), Math.round(this.svY() + (1.0F - (float)fraction) * this.svH())};
      }

      private float rainbowY() {
         return this.y + this.head() + 132 + 17.0F - 8.0F;
      }

      private float speedX() {
         return this.svX() + 34.0F + 76.0F + 52.0F;
      }

      private float speedW() {
         return Math.max(60.0F, Math.min(180.0F, this.x + this.w - 16 - this.speedX() - 44.0F));
      }

      public int[] rainbowPoint() {
         return new int[]{Math.round(this.svX() + 17.0F), Math.round(this.rainbowY())};
      }

      public int[] speedPoint(double fraction) {
         return new int[]{Math.round(this.speedX() + (float)fraction * this.speedW()), Math.round(this.rainbowY())};
      }

      private void drawRainbow(Widgets.Ctx c) {
         Paint p = c.p;
         float cy = this.rainbowY();
         this.rainbow = Widgets.approach(this.rainbow, this.s.isRainbow() ? 1.0F : 0.0F, c.dt, 18.0F);
         Widgets.drawSwitch(p, this.svX(), cy - 10.0F, this.rainbow, 0.0F);
         p.text("Rainbow", this.svX() + 44.0F, cy, 12.5F, 0, this.s.isRainbow() ? -1512463 : -6511694);
         if (!(this.rainbow < 0.02F)) {
            float a = p.getAlpha();
            p.setAlpha(a * this.rainbow);
            float x0 = this.speedX();
            float kx = x0 + this.speedW() * (Math.max(1, this.s.getRainbow()) - 1) / 99.0F;
            p.textRight("Speed", x0 - 12.0F, cy, 12.0F, 0, -6511694);
            p.round(x0, cy - 2.0F, this.speedW(), 4.0F, 2.0F, -14012617);
            p.round(x0, cy - 2.0F, kx - x0, 4.0F, 2.0F, -9667073);
            p.circle(kx, cy, 7.0F, -657414);
            p.text(this.s.getRainbow() + "%", x0 + this.speedW() + 14.0F, cy, 12.0F, 1, this.dragging == 4 ? -9667073 : -6511694);
            p.setAlpha(a);
         }
      }

      private void syncHsv() {
         float[] hsv = Colors.toHsv(this.s.base());
         if (hsv[2] > 0.01F && hsv[1] > 0.01F) {
            this.hue = hsv[0];
         } else if (this.hue < 0.0F) {
            this.hue = 0.0F;
         }

         if (hsv[2] > 0.01F) {
            this.sat = hsv[1];
         }
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         this.open = Widgets.approach(this.open, this.expanded ? 1.0F : 0.0F, c.dt, 16.0F);
         this.hover = Widgets.approach(this.hover, hovered && c.mouseY < this.y + this.head() ? 1.0F : 0.0F, c.dt, 18.0F);
         if (this.hover > 0.01F) {
            p.round(this.x + 4, this.y + 3, this.w - 8, this.head() - 6, 9.0F, Colors.alpha(201326591, this.hover));
         }

         int argb = this.s.base();
         float cy = this.y + this.head() / 2.0F;
         String hex = this.s.isRainbow() ? "Rainbow" : String.format("#%06X", argb & 16777215);
         if (this.s.hasAlpha()) {
            hex = hex + String.format(" %d%%", Math.round((argb >>> 24) * 100 / 255.0F));
         }

         float hw = p.width(hex, 12.0F, 0);
         float sx = this.x + this.w - 16 - 24;
         p.textRight(hex, sx - 10.0F, cy, 12.0F, 0, -6511694);
         Widgets.labels(c, this, this.s.getName(), this.s.getDescription(), sx - 10.0F - hw - 4.0F, this.head());
         checker(p, sx, cy - 12.0F, 24.0F, 24.0F, 7.0F);
         p.round(sx, cy - 12.0F, 24.0F, 24.0F, 7.0F, this.s.get());
         p.stroke(sx, cy - 12.0F, 24.0F, 24.0F, 7.0F, 1.0F, 620756991);
         if (!(this.open < 0.02F)) {
            this.syncHsv();
            p.pushClip(this.x, this.y + this.head(), this.w, this.height() - this.head());
            float a = p.getAlpha();
            p.setAlpha(a * Widgets.ease(this.open));
            float x0 = this.svX();
            float y0 = this.svY();
            float sw = this.svW();
            float sh = this.svH();
            int pure = Colors.hsv(this.hue, 1.0F, 1.0F, 255);
            p.gradient(x0, y0, sw, sh, -1, pure, -1, pure);
            p.gradient(x0, y0, sw, sh, 0, 0, -16777216, -16777216);
            p.stroke(x0, y0, sw, sh, 2.0F, 1.0F, 352321535);
            float[] hsv = Colors.toHsv(argb);
            float mx = x0 + this.sat * sw;
            float my = y0 + (1.0F - hsv[2]) * sh;
            p.circle(mx, my, 6.0F, -1);
            p.circle(mx, my, 4.5F, argb | 0xFF000000);
            float hx = this.hueX();
            int steps = 6;

            for (int i = 0; i < steps; i++) {
               int top = Colors.hsv((float)i / steps, 1.0F, 1.0F, 255);
               int bottom = Colors.hsv((float)(i + 1) / steps, 1.0F, 1.0F, 255);
               p.gradient(hx, y0 + sh * i / steps, 14.0F, sh / steps + 0.5F, top, top, bottom, bottom);
            }

            p.stroke(hx, y0, 14.0F, sh, 3.0F, 1.0F, 352321535);
            float hy = y0 + this.hue * sh;
            p.round(hx - 2.0F, hy - 3.0F, 18.0F, 6.0F, 3.0F, -1);
            float right = hx + 14.0F;
            if (this.s.hasAlpha()) {
               float ax = this.alphaX();
               checker(p, ax, y0, 14.0F, sh, 3.0F);
               int opaque = argb | 0xFF000000;
               p.gradient(ax, y0, 14.0F, sh, opaque, opaque, argb & 16777215, argb & 16777215);
               p.stroke(ax, y0, 14.0F, sh, 3.0F, 1.0F, 352321535);
               float ay = y0 + (1.0F - (argb >>> 24) / 255.0F) * sh;
               p.round(ax - 2.0F, ay - 3.0F, 18.0F, 6.0F, 3.0F, -1);
               right = ax + 14.0F;
            }

            float px = right + 20.0F;
            float avail = this.x + this.w - 16 - px;
            if (avail >= 150.0F) {
               p.text("Presets", px, y0 + 6.0F, 11.5F, 0, -9209206);

               for (int i = 0; i < PRESETS.length; i++) {
                  float bx = px + i % 5 * 30;
                  float by = y0 + 20.0F + i / 5 * 30;
                  p.round(bx, by, 22.0F, 22.0F, 6.0F, PRESETS[i]);
                  p.stroke(bx, by, 22.0F, 22.0F, 6.0F, 1.0F, 620756991);
               }

               p.text("Right-click to reset", px, y0 + 92.0F, 11.5F, 0, -9209206);
            }

            if (this.s.canRainbow()) {
               this.drawRainbow(c);
            }

            p.setAlpha(a);
            p.popClip();
         }
      }

      static void checker(Paint p, float x, float y, float w, float h, float r) {
         p.round(x, y, w, h, r, -4209460);
         float cell = 4.0F;
         p.pushClip(x + 1.0F, y + 1.0F, w - 2.0F, h - 2.0F);

         for (float yy = y; yy < y + h; yy += cell) {
            for (float xx = x + (int)((yy - y) / cell) % 2 * cell; xx < x + w; xx += cell * 2.0F) {
               p.rect(xx, yy, cell, cell, -7564645);
            }
         }

         p.popClip();
      }

      private int presetAt(int mx, int my) {
         float right = this.s.hasAlpha() ? this.alphaX() + 14.0F : this.hueX() + 14.0F;
         float px = right + 20.0F;
         float y0 = this.svY();

         for (int i = 0; i < PRESETS.length; i++) {
            float bx = px + i % 5 * 30;
            float by = y0 + 20.0F + i / 5 * 30;
            if (mx >= bx && mx < bx + 22.0F && my >= by && my < by + 22.0F && this.x + this.w - 16 - px >= 150.0F) {
               return i;
            }
         }

         return -1;
      }

      private void dragTo(int mx, int my) {
         if (this.dragging == 4) {
            this.s.setRainbow(Math.round(1.0F + clamp((mx - this.speedX()) / this.speedW()) * 99.0F));
         } else {
            int argb = this.s.base();
            int alpha = argb >>> 24;
            float[] hsv = Colors.toHsv(argb);
            float value = hsv[2];
            if (this.dragging == 1) {
               this.sat = clamp((mx - this.svX()) / this.svW());
               value = 1.0F - clamp((my - this.svY()) / this.svH());
            } else if (this.dragging == 2) {
               this.hue = Math.min(0.999F, clamp((my - this.svY()) / this.svH()));
            } else if (this.dragging == 3) {
               alpha = Math.round(255.0F * (1.0F - clamp((my - this.svY()) / this.svH())));
            }

            this.s.set(Colors.hsv(this.hue, this.sat, value, this.s.hasAlpha() ? alpha : 255));
         }
      }

      private static float clamp(float v) {
         return Math.max(0.0F, Math.min(1.0F, v));
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (my < this.y + this.head()) {
            if (button == 0) {
               this.expanded = !this.expanded;
               if (this.expanded) {
                  this.hue = -1.0F;
                  this.syncHsv();
               }
            } else if (button == 1) {
               this.s.reset();
               this.hue = -1.0F;
               this.syncHsv();
            }

            return true;
         } else if (this.expanded && button == 0) {
            this.syncHsv();
            if (my >= this.y + this.head() + 132 - 6) {
               if (mx < this.svX() + 34.0F + 72.0F) {
                  if (this.s.isRainbow()) {
                     this.speed = this.s.getRainbow();
                     this.s.setRainbow(0);
                  } else {
                     this.s.setRainbow(this.speed);
                  }
               } else if (this.s.isRainbow() && mx >= this.speedX() - 10.0F && mx < this.speedX() + this.speedW() + 10.0F) {
                  this.dragging = 4;
                  this.dragTo(mx, my);
               }

               return true;
            } else {
               int preset = this.presetAt(mx, my);
               if (preset >= 0) {
                  int alpha = this.s.hasAlpha() ? this.s.base() >>> 24 : 255;
                  this.s.set(alpha << 24 | PRESETS[preset] & 16777215);
                  this.hue = -1.0F;
                  this.syncHsv();
                  return true;
               } else {
                  if (mx >= this.svX() - 4.0F && mx < this.svX() + this.svW() + 4.0F) {
                     this.dragging = 1;
                  } else if (mx >= this.hueX() - 4.0F && mx < this.hueX() + 18.0F) {
                     this.dragging = 2;
                  } else {
                     if (!this.s.hasAlpha() || !(mx >= this.alphaX() - 4.0F) || !(mx < this.alphaX() + 18.0F)) {
                        return true;
                     }

                     this.dragging = 3;
                  }

                  this.dragTo(mx, my);
                  return true;
               }
            }
         } else {
            if (button == 1) {
               this.s.reset();
            }

            return true;
         }
      }

      @Override
      public void mouseDrag(int mx, int my) {
         if (this.dragging != 0) {
            this.dragTo(mx, my);
         }
      }

      @Override
      public void mouseUp() {
         this.dragging = 0;
      }
   }

   public static final class Ctx {
      public Paint p;
      public float dt;
      public int mouseX;
      public int mouseY;
      public long now;
      public Widgets.Popover popover;
   }

   public abstract static class Dropdown extends Widgets.Widget {
      boolean open;
      float selInset = 16.0F;
      float selX0;
      float selX1;

      abstract String[] items();

      abstract int selected();

      abstract void pick(int var1);

      final boolean overSelect(int mx) {
         return mx >= this.selX0 && mx < this.selX1;
      }

      final float drawSelect(Paint p, String value, float cy, float least, int colour) {
         float bw = Math.min(Math.max(least, p.width(value, 12.5F, 0) + 44.0F), this.w * 0.5F);
         float bx = this.x + this.w - this.selInset - bw;
         p.round(bx, cy - 15.0F, bw, 30.0F, 9.0F, this.open ? -14209994 : Colors.mix(-14670803, -14209994, this.hover));
         p.stroke(bx, cy - 15.0F, bw, 30.0F, 9.0F, 1.0F, this.open ? Colors.alpha(-9667073, 0.6F) : 352321535);
         p.text(p.fit(value, bw - 40.0F, 12.5F, 0), bx + 12.0F, cy, 12.5F, 0, colour);
         p.icon("chevrons-up-down", bx + bw - 16.0F, cy, 13.0F, -9209206);
         this.selX0 = bx;
         this.selX1 = bx + bw;
         return bx;
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         this.open = button == 0 && this.overSelect(mx) && this.items().length > 0;
         return this.open;
      }

      final Widgets.Popover popover() {
         Widgets.Popover pop = new Widgets.Popover(this, this.items(), this.selected(), this::pick);
         pop.w = Math.max(this.selX1 - this.selX0, 140.0F);
         pop.x = this.selX1 - pop.w;
         pop.y = this.y + this.height() / 2.0F + 18.0F;
         return pop;
      }
   }

   public static final class Header extends Widgets.Widget {
      private final String text;

      public Header(String text) {
         this.text = text;
         this.grouped = false;
      }

      @Override
      public String label() {
         return this.text;
      }

      @Override
      public int height() {
         return 30;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         c.p.text(this.text.toUpperCase(Locale.ROOT), this.x + 4, this.y + 19, 10.5F, 1, -9209206);
      }
   }

   static final class Input {
      private final TextBox box;
      boolean editing;

      Input(int maxLength) {
         this.box = new TextBox(maxLength);
      }

      Input(int maxLength, IntPredicate allowed) {
         this.box = new TextBox(maxLength, allowed);
      }

      void start(String value) {
         this.editing = true;
         this.box.set(value);
      }

      String draft() {
         return this.box.edit.text();
      }

      void set(String value) {
         this.box.set(value);
      }

      void press(int mx, String value) {
         if (!this.editing) {
            this.start(value);
         }

         this.box.press(mx);
      }

      void draw(Widgets.Ctx c, float x, float cy, float w, String value, String hint, float left) {
         Paint p = c.p;
         p.round(x, cy - 15.0F, w, 30.0F, 8.0F, -15789802);
         p.stroke(x, cy - 15.0F, w, 30.0F, 8.0F, 1.0F, this.editing ? Colors.alpha(-9667073, 0.85F) : 620756991);
         float room = w - left - 13.0F;
         if (!this.editing && !this.box.edit.text().equals(value)) {
            this.box.set(value);
         }

         if (value.isEmpty() && !this.editing) {
            p.text(p.fit(hint, room, 12.5F, 0), x + left, cy, 12.5F, 0, -9209206);
         }

         this.box.draw(c, x + left, cy, room, 12.5F, -1512463, this.editing);
      }

      TextBox box() {
         return this.box;
      }

      boolean type(char ch, int key) {
         return this.box.key(ch, key) == 2;
      }
   }

   public static final class Key extends Widgets.Widget {
      public static Function<KeySetting, String> conflicts = k -> null;
      private final KeySetting s;
      private final String name;
      private final String description;
      private final Widgets.KeyChip chip;

      public Key(KeySetting s) {
         this(s, s.getName(), s.getDescription());
      }

      public Key(KeySetting s, String name, String description) {
         this.s = s;
         this.name = name;
         this.description = description;
         this.chip = new Widgets.KeyChip(s);
      }

      @Override
      public String label() {
         return this.name;
      }

      @Override
      public int height() {
         return this.wrapped + Widgets.rowHeight(this.description.isEmpty() && conflicts.apply(this.s) == null ? "" : "x");
      }

      @Override
      public boolean isCapturingKeys() {
         return this.chip.listening;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered || this.chip.listening);
         float bw = this.chip.width(p);
         float bx = this.x + this.w - 16 - bw;
         String clash = this.chip.listening ? null : conflicts.apply(this.s);
         if (clash == null) {
            Widgets.labels(c, this, this.name, this.description, bx);
         } else {
            float maxW = bx - (this.x + 16) - 12.0F;
            this.drawName(c, this.name, this.y + 19, maxW);
            p.text(p.fit(clash, maxW, 11.5F, 0), this.x + 16, this.y + 37, 11.5F, 0, -1019528);
         }

         this.chip.draw(c, bx, this.y + this.height() / 2.0F, bw);
      }

      public static String keyName(int code) {
         if (code == 0) {
            return "None";
         } else if (code >= 0 && code < 256) {
            String n = Keyboard.getKeyName(code);
            return n == null ? "Key " + code : n;
         } else {
            return C_76792751.m_24794391(code);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0) {
            this.chip.listening = true;
            return true;
         } else if (button == 1) {
            this.s.reset();
            this.chip.listening = false;
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean captureMouse(int button) {
         return this.chip.mouse(button);
      }

      @Override
      public void blur() {
         this.chip.listening = false;
      }

      @Override
      public boolean keyTyped(char ch, int key) {
         if (!this.chip.listening) {
            return false;
         } else {
            this.chip.key(key);
            return true;
         }
      }
   }

   static final class KeyChip {
      private final KeySetting s;
      boolean listening;

      KeyChip(KeySetting s) {
         this.s = s;
      }

      private String text() {
         return this.listening ? "Press a key…" : Widgets.Key.keyName(this.s.get());
      }

      float width(Paint p) {
         return Math.max(64.0F, p.width(this.text(), 12.0F, 1) + 26.0F);
      }

      void draw(Widgets.Ctx c, float bx, float cy, float bw) {
         Paint p = c.p;
         if (this.listening) {
            InputMethod.key();
         }

         p.round(bx, cy - 14.0F, bw, 28.0F, 8.0F, this.listening ? Colors.mix(-14670803, -9667073, 0.16F) : -14670803);
         float pulse = this.listening ? 0.55F + 0.45F * (float)Math.sin(c.now / 1.6E8) : 0.0F;
         p.stroke(bx, cy - 14.0F, bw, 28.0F, 8.0F, 1.0F, this.listening ? Colors.alpha(-9667073, pulse) : 620756991);
         p.hline(bx + 4.0F, cy + 13.0F, bw - 8.0F, this.listening ? 0 : 805306368);
         p.textCentre(this.text(), bx + bw / 2.0F, cy, 12.0F, 1, this.listening ? -9667073 : -1512463);
      }

      void key(int key) {
         this.listening = false;
         if (key != 1) {
            this.s.set(key != 14 && key != 211 ? key : 0);
         }
      }

      boolean mouse(int button) {
         if (this.listening && button >= 2) {
            this.listening = false;
            this.s.set(button - 100);
            return true;
         } else {
            return false;
         }
      }
   }

   public static final class ModuleCard extends Widgets.Widget {
      final Module module;
      private static final int STAR = 26;
      static final int HEIGHT = 68;
      static final int PREVIEW = 88;
      private final Runnable open;
      private final Runnable favoritesChanged;
      private float on;
      private float starHover;
      long appear;
      private final Setting<?> found;
      private final boolean tall;

      public ModuleCard(Module module, Setting<?> found, boolean tall, Runnable open, Runnable favoritesChanged) {
         this.module = module;
         this.tall = tall;
         this.found = found;
         this.open = open;
         this.favoritesChanged = favoritesChanged;
         this.on = module.isEnabled() ? 1.0F : 0.0F;
         this.grouped = false;
      }

      public Module module() {
         return this.module;
      }

      public Setting<?> found() {
         return this.found;
      }

      private String text() {
         String text = this.found == null ? this.module.getDescription() : this.found.getName();
         return text == null ? "" : text;
      }

      @Override
      public String label() {
         return this.module.getName();
      }

      private float starX() {
         return this.x + this.w - 54 - 26;
      }

      private float textRoom() {
         return this.w - 62 - 58 - 26;
      }

      public String[] keptLines() {
         return super.lines;
      }

      public String[] freshLines(Paint p) {
         return Widgets.wrap(p, this.text(), this.textRoom(), 11.5F);
      }

      public int[] starPoint() {
         return new int[]{Math.round(this.starX() + 13.0F), this.y + this.height() - 34};
      }

      public int[] switchPoint() {
         return new int[]{this.x + this.w - 31, this.y + this.height() - 34};
      }

      @Override
      public int height() {
         return this.tall ? 156 : 68;
      }

      float[] previewRoom(long now) {
         return this.tall && now - this.appear >= 220000000L ? new float[]{this.x + 16, this.y + 14, this.w - 32, 70.0F} : null;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         float in = Math.max(0.0F, Math.min(1.0F, (float)(c.now - this.appear) / 2.2E8F));
         if (!(in <= 0.0F)) {
            float e = Widgets.ease(in);
            float saved = p.getAlpha();
            p.setAlpha(saved * e);
            float sy = (1.0F - e) * 8.0F;
            this.hover = Widgets.approach(this.hover, hovered ? 1.0F : 0.0F, c.dt, 16.0F);
            this.on = Widgets.approach(this.on, this.module.isEnabled() ? 1.0F : 0.0F, c.dt, 16.0F);
            float top = this.y + sy;
            int h = this.height();
            p.round(this.x, top, this.w, h, 12.0F, Colors.mix(-15394785, -15065819, this.hover));
            p.stroke(this.x, top, this.w, h, 12.0F, 1.0F, Colors.mix(352321535, 620756991, this.hover));
            if (this.tall) {
               p.round(this.x + 8, top + 8.0F, this.w - 16, 82.0F, 8.0F, -16118769);
               if (!AetherisScreen.hasPreview(this.module)) {
                  p.icon(Icons.forModule(this.module.getId()), this.x + this.w / 2.0F, top + 5.0F + 44.0F, 28.0F, Colors.mix(-9209206, -6511694, this.on));
               }

               top += 88.0F;
               h = 68;
            }

            int tile = Colors.mix(-14670805, Colors.mix(-14670805, -9667073, 0.18F), this.on);
            p.round(this.x + 14, top + h / 2.0F - 18.0F, 36.0F, 36.0F, 10.0F, tile);
            p.icon(Icons.forModule(this.module.getId()), this.x + 32, top + h / 2.0F, 17.0F, Colors.mix(-6511694, -9667073, this.on));
            float textX = this.x + 62;
            float room = this.textRoom();
            String[] lines = this.descriptionLines(p, this.text(), room, 2);
            float first = top + h / 2.0F - (lines.length > 1 ? 17 : 9);
            p.text(p.fit(this.module.getName(), room, 13.5F, 1), textX, first, 13.5F, 1, -1512463);

            for (int i = 0; i < lines.length; i++) {
               p.text(lines[i], textX, first + 19.0F + i * 14, 11.5F, 0, -9209206);
            }

            boolean overStar = hovered && c.mouseY >= top && c.mouseX >= this.starX() && c.mouseX < this.starX() + 26.0F;
            this.starHover = Widgets.approach(this.starHover, overStar ? 1.0F : 0.0F, c.dt, 18.0F);
            float star = this.module.isFavorite() ? 1.0F : this.hover;
            if (star > 0.01F) {
               p.icon(
                  "star",
                  this.starX() + 13.0F,
                  top + h / 2.0F,
                  15.0F,
                  Colors.alpha(this.module.isFavorite() ? -9667073 : Colors.mix(-9209206, -1512463, this.starHover), star)
               );
            }

            Widgets.drawSwitch(p, this.x + this.w - 48, top + h / 2.0F - 10.0F, this.on, this.hover);
            p.setAlpha(saved);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         boolean below = my >= this.y + this.height() - 68;
         if (button == 0 && below && mx >= this.x + this.w - 54) {
            this.module.toggle();
            return true;
         } else if (button == 0 && below && mx >= this.starX()) {
            this.module.setFavorite(!this.module.isFavorite());
            this.favoritesChanged.run();
            return true;
         } else if (button != 0 && button != 1) {
            return false;
         } else {
            if (this.module.getSettings().isEmpty() && !(this.module instanceof HudModule)) {
               this.module.toggle();
            } else {
               this.open.run();
            }

            return true;
         }
      }

      @Override
      void activate() {
         this.open.run();
      }

      @Override
      void adjust(int direction) {
         this.module.setEnabled(direction > 0);
      }
   }

   public static final class Note extends Widgets.Widget {
      private final Supplier<String> text;

      public Note(Supplier<String> text) {
         this.text = text;
      }

      @Override
      public int height() {
         return this.wrapped + 40;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         String[] lines = Widgets.wrap(p, this.text.get(), this.w - 32, 12.0F);

         for (int i = 0; i < lines.length; i++) {
            p.text(lines[i], this.x + 16, this.y + 20 + i * 15, 12.0F, 0, -6511694);
         }

         this.wrapped = (lines.length - 1) * 15;
      }
   }

   public static final class Popover {
      final Widgets.Widget owner;
      final String[] items;
      final int selected;
      final Consumer<Integer> pick;
      float x;
      float y;
      float w;
      long opened;
      int shown;
      int first;

      Popover(Widgets.Widget owner, String[] items, int selected, Consumer<Integer> pick) {
         this.owner = owner;
         this.items = items;
         this.selected = selected;
         this.pick = pick;
         this.shown = items.length;
      }

      int itemHeight() {
         return 30;
      }

      float height() {
         return this.shown * this.itemHeight() + 8;
      }

      void fit(float top, float bottom) {
         this.shown = Math.max(1, Math.min(this.items.length, (int)((bottom - top - 8.0F) / this.itemHeight())));
         this.y = Math.max(top, Math.min(this.y, bottom - this.height()));
         this.first = 0;
         this.scroll(this.selected - this.shown / 2);
      }

      void scroll(int items) {
         this.first = Math.max(0, Math.min(this.items.length - this.shown, this.first + items));
      }
   }

   static final class Search extends Widgets.Widget {
      private final String hint;
      private final Consumer<String> changed;
      private final Widgets.Input input = new Widgets.Input(42);

      Search(String hint, Consumer<String> changed) {
         this.hint = hint;
         this.changed = changed;
         this.grouped = false;
      }

      @Override
      public String label() {
         return this.hint;
      }

      @Override
      public int height() {
         return 34;
      }

      @Override
      public boolean isCapturingKeys() {
         return this.input.editing;
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         float cy = this.y + this.height() / 2.0F;
         this.input.draw(c, this.x, cy, this.w, this.input.draft(), this.hint, 32.0F);
         c.p.icon("search", this.x + 17, cy, 14.0F, this.input.editing ? -9667073 : -9209206);
         if (!this.input.draft().isEmpty()) {
            c.p.icon("x", this.x + this.w - 16, cy, 13.0F, -6511694);
         }
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         boolean clear = button == 1 || mx >= this.x + this.w - 30;
         if (clear && !this.input.draft().isEmpty()) {
            this.input.set("");
            this.changed.accept("");
         } else if (button == 0) {
            this.input.press(mx, this.input.draft());
         }

         this.input.editing = true;
         return true;
      }

      @Override
      public void blur() {
         this.input.editing = false;
      }

      @Override
      void activate() {
         this.input.editing = true;
      }

      @Override
      public boolean keyTyped(char ch, int key) {
         if (key == 1 && !this.input.draft().isEmpty()) {
            this.input.set("");
            this.changed.accept("");
         } else if (key == 1 || key == 28 || key == 156 || key == 15) {
            this.input.editing = false;
         } else if (this.input.type(ch, key)) {
            this.changed.accept(this.input.draft());
         }

         return true;
      }
   }

   public static class Slider extends Widgets.Widget {
      private final SliderSetting s;
      private boolean dragging;
      private float shown = -1.0F;
      private float grab;

      public Slider(SliderSetting s) {
         this.s = s;
      }

      @Override
      public String label() {
         return this.s.getName();
      }

      @Override
      public int height() {
         return this.wrapped + Widgets.rowHeight(this.described(this.s));
      }

      private float trackW() {
         return Math.max(90.0F, Math.min(220.0F, this.w * (this.brief ? 0.32F : 0.38F)) - this.inset());
      }

      private float trackX0() {
         return this.x + this.w - 18 - this.inset() - this.trackW();
      }

      private float trackX1() {
         return this.x + this.w - 18 - this.inset();
      }

      float inset() {
         return 0.0F;
      }

      public int[] pointAt(double fraction) {
         return new int[]{Math.round(this.trackX0() + (float)fraction * (this.trackX1() - this.trackX0())), this.y + this.height() / 2};
      }

      public static String format(SliderSetting s) {
         String custom = s.customText();
         if (custom != null) {
            return custom;
         } else {
            double v = s.get();
            double step = s.getStep();
            int decimals = step <= 0.0 ? 2 : (step == Math.rint(step) ? 0 : (Math.abs(step * 10.0 - Math.rint(step * 10.0)) < 1.0E-6 ? 1 : 2));
            String t = decimals == 0 ? Long.toString(Math.round(v)) : String.format(Locale.ROOT, decimals == 1 ? "%.1f" : "%.2f", v);
            return t + s.getSuffix();
         }
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Paint p = c.p;
         Widgets.hoverWash(c, this, hovered || this.dragging);
         float target = (float)this.s.getFraction();
         this.shown = this.shown < 0.0F ? target : Widgets.approach(this.shown, target, c.dt, this.dragging ? 40.0F : 20.0F);
         this.grab = Widgets.approach(this.grab, this.dragging ? 1.0F : 0.0F, c.dt, 18.0F);
         float x0 = this.trackX0();
         float x1 = this.trackX1();
         float cy = this.y + this.height() / 2.0F;
         String v = format(this.s);
         float vw = p.width(v, 12.0F, 1);
         p.textRight(v, x0 - 14.0F, cy, 12.0F, 1, this.dragging ? -9667073 : -6511694);
         Widgets.labels(c, this, this.s.getName(), this.described(this.s), x0 - 14.0F - Math.max(56.0F, vw) - 4.0F);
         p.round(x0, cy - 2.0F, x1 - x0, 4.0F, 2.0F, -14012617);
         float kx = x0 + (x1 - x0) * this.shown;
         p.round(x0, cy - 2.0F, kx - x0, 4.0F, 2.0F, -9667073);
         float r = 7.0F + this.hover * 1.0F;
         if (this.grab > 0.01F) {
            p.circle(kx, cy, r + 5.0F * this.grab, Colors.alpha(-9667073, 0.22F * this.grab));
         }

         p.shadow(kx - r, cy - r, r * 2.0F, r * 2.0F, r, 4.0F, 1342177280);
         p.circle(kx, cy, r, -657414);
      }

      private void setFromMouse(int mx) {
         this.s.setFraction((double)(mx - this.trackX0()) / Math.max(1.0F, this.trackX1() - this.trackX0()));
      }

      @Override
      void adjust(int direction) {
         this.s.set(this.s.get() + direction * this.s.getStep());
      }

      public void step(int direction) {
         this.adjust(direction);
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0) {
            if (mx >= this.trackX0() - 10.0F) {
               this.dragging = true;
               this.setFromMouse(mx);
            }

            return true;
         } else if (button == 1) {
            this.s.reset();
            return true;
         } else {
            return false;
         }
      }

      @Override
      public void mouseDrag(int mx, int my) {
         if (this.dragging) {
            this.setFromMouse(mx);
         }
      }

      @Override
      public void mouseUp() {
         this.dragging = false;
      }
   }

   public static final class Text extends Widgets.Widget {
      private final TextSetting s;
      private final Widgets.Input input;

      public Text(TextSetting s) {
         this.s = s;
         this.input = new Widgets.Input(s.getMaxLength());
      }

      @Override
      public String label() {
         return this.s.getName();
      }

      @Override
      public int height() {
         return this.wrapped + Widgets.rowHeight(this.s.getDescription());
      }

      @Override
      public boolean isCapturingKeys() {
         return this.input.editing;
      }

      public boolean isEditing() {
         return this.input.editing;
      }

      private float fieldWidth() {
         return Math.min(220.0F, Math.max(120.0F, this.w * 0.36F));
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Widgets.hoverWash(c, this, hovered || this.input.editing);
         float fw = this.fieldWidth();
         float fx = this.x + this.w - 16 - fw;
         Widgets.labels(c, this, this.s.getName(), this.s.getDescription(), fx);
         String shown = this.s.isSecret() && !this.input.editing ? "•".repeat(Math.min(16, this.s.get().length())) : this.s.get();
         this.input.draw(c, fx, this.y + this.height() / 2.0F, fw, shown, "Empty", 11.0F);
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 1) {
            this.s.reset();
            this.input.editing = false;
            return true;
         } else {
            if (button == 0) {
               if (mx >= this.x + this.w - 16 - this.fieldWidth()) {
                  this.input.press(mx, this.s.get());
               } else if (!this.input.editing) {
                  this.input.start(this.s.get());
               }
            }

            return button == 0;
         }
      }

      @Override
      public void blur() {
         if (this.input.editing) {
            this.input.editing = false;
            this.s.set(this.input.draft());
         }
      }

      @Override
      void activate() {
         if (!this.input.editing) {
            this.input.start(this.s.get());
         }
      }

      @Override
      public boolean keyTyped(char ch, int key) {
         if (!this.input.editing) {
            return false;
         } else {
            if (key == 1) {
               this.input.editing = false;
            } else if (key != 28 && key != 156 && key != 15) {
               this.input.type(ch, key);
            } else {
               this.blur();
            }

            return true;
         }
      }
   }

   public static final class Toggle extends Widgets.Widget {
      private final String name;
      private final String description;
      private final BooleanSupplier getter;
      private final Consumer<Boolean> setter;
      private float on;

      public Toggle(String name, String description, BooleanSupplier getter, Consumer<Boolean> setter) {
         this.name = name;
         this.description = description;
         this.getter = getter;
         this.setter = setter;
         this.on = getter.getAsBoolean() ? 1.0F : 0.0F;
      }

      @Override
      public String label() {
         return this.name;
      }

      @Override
      public int height() {
         return this.wrapped + Widgets.rowHeight(this.description);
      }

      @Override
      void draw(Widgets.Ctx c, boolean hovered) {
         Widgets.hoverWash(c, this, hovered);
         this.on = Widgets.approach(this.on, this.getter.getAsBoolean() ? 1.0F : 0.0F, c.dt, 16.0F);
         Widgets.labels(c, this, this.name, this.description, this.x + this.w - 16 - 34);
         Widgets.drawSwitch(c.p, this.x + this.w - 16 - 34, this.y + this.height() / 2.0F - 10.0F, this.on, this.hover);
      }

      @Override
      public boolean mouseDown(int mx, int my, int button) {
         if (button == 0) {
            this.setter.accept(!this.getter.getAsBoolean());
            return true;
         } else {
            return false;
         }
      }

      @Override
      void adjust(int direction) {
         this.setter.accept(direction > 0);
      }
   }

   public abstract static class Widget {
      public int x;
      public int y;
      public int w;
      BooleanSupplier visible;
      float hover;
      boolean grouped = true;
      boolean brief;
      int wrapped;
      private String[] lines;
      private String linesOf;
      private int linesRoom;
      private ResetArrow arrow;

      final String described(Setting<?> s) {
         return this.brief ? "" : s.getDescription();
      }

      final String[] descriptionLines(Paint p, String text, float room, int most) {
         if (this.lines == null || !text.equals(this.linesOf) || this.linesRoom != (int)room) {
            this.lines = Widgets.wrap(p, text, room, 11.5F, most);
            this.linesOf = text;
            this.linesRoom = (int)room;
         }

         return this.lines;
      }

      public final boolean isVisible() {
         return this.visible == null || this.visible.getAsBoolean();
      }

      public abstract int height();

      public String label() {
         return "";
      }

      public final void place(int x, int y, int w) {
         this.x = x;
         this.y = y;
         this.w = w;
      }

      abstract void draw(Widgets.Ctx var1, boolean var2);

      public boolean mouseDown(int mx, int my, int button) {
         return false;
      }

      public void mouseDrag(int mx, int my) {
      }

      public void mouseUp() {
      }

      public boolean keyTyped(char ch, int key) {
         return false;
      }

      public boolean isCapturingKeys() {
         return false;
      }

      public boolean captureMouse(int button) {
         return false;
      }

      public boolean contains(int mx, int my) {
         return mx >= this.x && mx < this.x + this.w && my >= this.y && my < this.y + this.height();
      }

      void adjust(int direction) {
      }

      public void blur() {
      }

      final Widgets.Widget resettable(Setting<?> setting) {
         this.arrow = new ResetArrow(setting);
         return this;
      }

      final boolean isFor(Setting<?> setting) {
         return this.arrow != null && this.arrow.isFor(setting);
      }

      final void placeReset(float atX, float atY) {
         this.arrow.place(atX - this.x, atY - this.y);
      }

      final boolean clickReset(int mx, int my) {
         if (this.arrow != null && this.arrow.contains(mx - this.x, my - this.y)) {
            this.blur();
            this.arrow.reset();
            this.wasReset();
            return true;
         } else {
            return false;
         }
      }

      public final int[] resetPoint() {
         return this.arrow != null && this.arrow.isShown() ? new int[]{Math.round(this.x + this.arrow.x()), Math.round(this.y + this.arrow.y())} : null;
      }

      void wasReset() {
      }

      final void drawName(Widgets.Ctx c, String name, float cy, float maxW) {
         Paint p = c.p;
         boolean shown = this.arrow != null && this.arrow.isShown();
         float tw = p.text(p.fit(name, shown ? maxW - 22.0F : maxW, 13.0F, 0), this.x + 16, cy, 13.0F, 0, -1512463);
         if (shown) {
            this.placeReset(this.x + 16 + tw + 13.0F, cy);
            this.arrow.hover = Widgets.approach(this.arrow.hover, this.arrow.contains(c.mouseX - this.x, c.mouseY - this.y) ? 1.0F : 0.0F, c.dt, 18.0F);
            p.icon("rotate-ccw", this.x + this.arrow.x(), cy, 12.0F, Colors.mix(-9209206, -1512463, this.arrow.hover));
         }
      }

      void activate() {
         this.mouseDown(this.x + this.w / 3, this.y + this.height() / 2, 0);
         this.mouseUp();
      }
   }
}
