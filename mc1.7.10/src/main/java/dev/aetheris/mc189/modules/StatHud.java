package dev.aetheris.mc189.modules;

import com.google.gson.JsonObject;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.Rainbow;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.hud.HudIcons;

abstract class StatHud extends PvpHud {
   private static final float SHINE = 12.0F;
   private static final double SHINE_EVERY = 2.6;
   private static final double PULSE_EVERY = 1.6;
   private final EnumSetting<StatHud.Layout> layout = this.add(new EnumSetting<>("layout", "Layout", StatHud.Layout.STANDARD));
   private final BooleanSetting bar = this.add(new BooleanSetting("bar", "Show bar", true)).visibleWhen(this::numbers);
   private final EnumSetting<StatHud.Style> style = this.add(new EnumSetting<>("style", "Bar style", StatHud.Style.SEGMENTS)).visibleWhen(this::showsBar);
   private final SliderSetting width = this.add(new SliderSetting("width", "Minimum width", 104.0, 48.0, 200.0, 2.0).suffix(" px"))
      .visibleWhen(() -> this.layout.get() != StatHud.Layout.COMPACT);
   private final SliderSetting height = this.add(new SliderSetting("height", "Bar height", 2.0, 1.0, 8.0, 1.0).suffix(" px")).visibleWhen(this::customBar);
   private final BooleanSetting reverse = this.add(new BooleanSetting("reverse", "Fill from right", false)).visibleWhen(this::customBar);
   private final EnumSetting<StatHud.Motion> motion = this.add(new EnumSetting<>("motion", "Bar animation", StatHud.Motion.OFF))
      .describe("Shine lets a light run along the bar. Pulse makes it brighter and darker, faster when it is nearly empty. With both, changes glide.")
      .visibleWhen(this::customBar);
   private final ColorSetting barColor;
   private final ColorSetting track = this.add(new ColorSetting("track", "Empty bar color", 1448765825, true)).visibleWhen(this::customBar);
   private final ColorSetting labelColor = this.add(new ColorSetting("labelColor", "Label color", -4931887, false))
      .visibleWhen(() -> this.layout.get() == StatHud.Layout.STANDARD);
   private final BooleanSetting icon;
   boolean dirty = true;
   String label;
   String value = "";
   String detail = "";
   int valueColor;
   int detailColor;
   int meterColor;
   float progress;
   float reserve;
   int iconU;
   int iconV;
   private boolean live;
   private int rowHeight;
   private int barHeight;
   private int valueWidth;
   private int detailWidth;
   private boolean drawIcon;
   private boolean useClassic;
   private float shown;
   private double shownAt;
   private float light;

   StatHud(String id, String name, String description, Anchor anchor, float x, float y, int accent, boolean hasIcon) {
      super(id, name, description, anchor, x, y);
      this.label = name;
      this.barColor = this.add(new ColorSetting("barColor", "Bar color", accent, false)).visibleWhen(this::customBar);
      this.icon = hasIcon ? this.add(new BooleanSetting("icon", "Show icon", true)).visibleWhen(() -> this.numbers() && !this.classic()) : null;
      this.textColor.visibleWhen(this::numbers);
      this.shadow.visibleWhen(this::numbers);
   }

   final boolean numbers() {
      return this.layout.get() != StatHud.Layout.BAR;
   }

   final boolean showsBar() {
      return !this.numbers() || this.bar.get();
   }

   final boolean classic() {
      return this.showsBar() && this.style.get() == StatHud.Style.CLASSIC;
   }

   final boolean customBar() {
      return this.showsBar() && !this.classic();
   }

   final boolean showsGraphic() {
      return this.showsBar() || this.icon != null && this.icon.get();
   }

   final void watchSettings() {
      this.getSettings().forEach(setting -> setting.observe(() -> this.dirty = true));
   }

   @Override
   public void load(JsonObject in) {
      super.load(in);
      this.dirty = true;
   }

   abstract void present(boolean var1);

   abstract void tint();

   abstract int classicHeight();

   abstract void drawClassic(HudCanvas var1, float var2, float var3, int var4);

   int classicWidth() {
      return 90;
   }

   boolean classicFits() {
      return true;
   }

   boolean classicFillsRightToLeft() {
      return false;
   }

   @Override
   public final void update(HudCanvas canvas) {
      boolean playing = this.ready && this.hasContent();
      if (this.dirty || playing != this.live) {
         this.live = playing;
         this.reserve = -1.0F;
         this.present(this.live);
         this.useClassic = this.classic() && this.classicFits();
         this.dirty = false;
      }

      this.valueColor = this.textColor.get();
      this.meterColor = this.barColor.get();
      this.tint();
      int content = this.layout.get() == StatHud.Layout.COMPACT ? 0 : this.width.getInt() - 8;
      this.rowHeight = 0;
      if (this.numbers()) {
         this.drawIcon = this.icon != null && this.icon.get() && !this.useClassic;
         this.rowHeight = Math.max(canvas.fontHeight(), this.drawIcon ? 9 : 0);
         int leading = this.layout.get() == StatHud.Layout.STANDARD ? canvas.textWidth(this.label) + 6 : 0;
         if (this.drawIcon) {
            leading += 13;
         }

         this.valueWidth = canvas.textWidth(this.value);
         this.detailWidth = this.detail.isEmpty() ? 0 : canvas.textWidth(this.detail) + 4;
         content = Math.max(content, leading + this.valueWidth + this.detailWidth);
      }

      this.barHeight = 0;
      if (this.showsBar()) {
         content = Math.max(content, this.useClassic ? this.classicWidth() : 40);
         this.barHeight = this.useClassic ? this.classicHeight() : this.height.getInt();
      }

      int gap = this.rowHeight > 0 && this.barHeight > 0 ? 3 : 0;
      this.getElement().setSize(content + 8, this.rowHeight + gap + this.barHeight + (this.reserve >= 0.0F ? 2 : 0) + 8);
   }

   @Override
   final void drawContent(HudCanvas canvas) {
      int content = (int)this.getElement().getWidth() - 8;
      int right = 4 + content;
      if (this.rowHeight > 0) {
         int y = 4 + (this.rowHeight - canvas.fontHeight()) / 2;
         int x = 4;
         if (this.layout.get() == StatHud.Layout.COMPACT) {
            x += (content - this.valueWidth - this.detailWidth - (this.drawIcon ? 13 : 0)) / 2;
         }

         if (this.drawIcon) {
            pointIcon(canvas, x, 4 + (this.rowHeight - 9) / 2, this.iconU, this.iconV, 2.0F);
            x += 13;
         }

         if (this.layout.get() == StatHud.Layout.STANDARD) {
            this.text(canvas, this.label, x, y, this.labelColor.get());
            x = right - this.valueWidth - this.detailWidth;
         }

         this.text(canvas, this.value, x, y, this.valueColor);
         if (this.detailWidth > 0) {
            this.text(canvas, this.detail, x + this.valueWidth + 4, y, this.detailColor);
         }
      }

      if (this.barHeight != 0) {
         int top = 4 + (this.rowHeight == 0 ? 0 : this.rowHeight + 3);
         if (this.useClassic) {
            this.drawClassic(canvas, 4.0F, top, content);
         } else {
            this.drawMoving(canvas, 4, top, content);
         }

         if (this.reserve >= 0.0F) {
            this.drawBar(canvas, 4, top + this.barHeight + 1, content, 1, this.reserve, this.detailColor);
         }
      }
   }

   private void drawMoving(HudCanvas c, int x, int y, int width) {
      this.light = Float.NEGATIVE_INFINITY;
      if (this.motion.get() == StatHud.Motion.OFF) {
         this.drawBar(c, x, y, width, this.barHeight, this.progress, this.meterColor);
      } else {
         double now = Rainbow.seconds();
         double passed = now - this.shownAt;
         this.shown = !(passed < 0.0) && !(passed > 1.0) ? this.progress + (this.shown - this.progress) * (float)Math.exp(-passed / 0.12) : this.progress;
         this.shownAt = now;
         int color = this.meterColor;
         if (this.motion.get() == StatHud.Motion.PULSE) {
            double beats = now / 1.6 * (this.progress < 0.3F ? 2 : 1);
            color = lighter(color, 0.25F - 0.25F * (float)Math.cos(beats * 2.0 * Math.PI));
         } else {
            float along = Rainbow.round(now / 2.6) * 1.4F * (width + 24.0F) - 12.0F;
            this.light = this.reverse.get() ? x + width - along : x + along;
         }

         this.drawBar(c, x, y, width, this.barHeight, this.shown, color);
         this.light = Float.NEGATIVE_INFINITY;
      }
   }

   static int lighter(int color, float by) {
      int out = color & 0xFF000000;

      for (int shift = 0; shift < 24; shift += 8) {
         int part = color >> shift & 0xFF;
         out |= Math.round(part + (255 - part) * by) << shift;
      }

      return out;
   }

   private void fill(HudCanvas c, float from, float y, float to, float bottom, int color) {
      float lit = Math.max(from, this.light - 12.0F);
      float dark = Math.min(to, this.light + 12.0F);
      if (lit >= dark) {
         c.fillRect(from, y, to, bottom, color);
      } else {
         if (from < lit) {
            c.fillRect(from, y, lit, bottom, color);
         }

         for (float at = lit; at < dark; at++) {
            float end = Math.min(dark, at + 1.0F);
            c.fillRect(at, y, end, bottom, lighter(color, 0.7F * Math.max(0.0F, 1.0F - Math.abs((at + end) / 2.0F - this.light) / 12.0F)));
         }

         if (dark < to) {
            c.fillRect(dark, y, to, bottom, color);
         }
      }
   }

   private void drawBar(HudCanvas c, int x, int y, int width, int h, float fraction, int color) {
      int n = this.style.get() == StatHud.Style.SEGMENTS ? 10 : 1;
      float filled = Math.clamp(fraction, 0.0F, 1.0F) * n;
      boolean mirrored = this.useClassic ? this.classicFillsRightToLeft() : this.reverse.get();
      c.beginRects();

      try {
         for (int i = 0; i < n; i++) {
            int segment = mirrored ? n - 1 - i : i;
            int start = x + segment * (width + 1) / n;
            int end = x + (segment + 1) * (width + 1) / n - 1;
            float amount = Math.clamp(filled - i, 0.0F, 1.0F);
            float split = start + (end - start) * (mirrored ? 1.0F - amount : amount);
            float full = mirrored ? split : start;
            float fullEnd = mirrored ? end : split;
            float free = mirrored ? start : split;
            float freeEnd = mirrored ? split : end;
            if (free < freeEnd) {
               c.fillRect(free, y, freeEnd, y + h, this.track.get());
            }

            if (full < fullEnd) {
               this.fill(c, full, y, fullEnd, y + h, color);
            }
         }
      } finally {
         c.endRects();
      }
   }

   static void pointIcon(HudCanvas c, float x, float y, int u, int v, float points) {
      int empty = v == 27 && u == 88 ? 133 : 16;
      HudIcons.sprite(c, empty, v, 9, 9, x, y, 9.0F, 9.0F);
      if (points > 0.0F) {
         HudIcons.sprite(c, points <= 1.0F ? u + 9 : u, v, 9, 9, x, y, 9.0F, 9.0F);
      }
   }

   static String number(float value, int decimals) {
      if (decimals == 0) {
         return Integer.toString(Math.round(value));
      } else if (decimals == 1) {
         return oneDecimal(value);
      } else {
         long scaled = Math.round(value * 100.0);
         return scaled % 10L == 0L ? oneDecimal(value) : scaled / 100L + "." + (scaled % 100L < 10L ? "0" : "") + scaled % 100L;
      }
   }

   private static enum Layout {
      STANDARD,
      COMPACT,
      BAR;

      @Override
      public String toString() {
         return switch (this) {
            case STANDARD -> "Standard";
            case COMPACT -> "Compact";
            case BAR -> "Bar only";
         };
      }
   }

   private static enum Motion {
      OFF,
      SHINE,
      PULSE;

      @Override
      public String toString() {
         return switch (this) {
            case OFF -> "Off";
            case SHINE -> "Shine";
            case PULSE -> "Pulse";
         };
      }
   }

   private static enum Style {
      SOLID,
      SEGMENTS,
      CLASSIC;

      @Override
      public String toString() {
         return switch (this) {
            case SOLID -> "Solid";
            case SEGMENTS -> "Segments";
            case CLASSIC -> "Minecraft";
         };
      }
   }
}
