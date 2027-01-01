package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.hud.HudIcons;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_30281404;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_57778754;

final class PotionHud extends PvpHud {
   private static final String EMPTY = "No active effects";
   private static final String[] ROMAN = new String[]{"", "I", "II", "III", "IV", "V", "VI", "VII", "VIII", "IX", "X"};
   private static final String[] OVERFLOW = new String[C_26934808.f_21633586.length + 1];
   private final EnumSetting<PotionHud.Mode> mode = this.add(new EnumSetting<>("mode", "Style", PotionHud.Mode.STANDARD));
   private final EnumSetting<PotionHud.Layout> layout = this.add(new EnumSetting<>("layout", "Layout", PotionHud.Layout.VERTICAL));
   private final SliderSetting perRow = this.add(new SliderSetting("perRow", "Effects per row", 3.0, 1.0, 12.0, 1.0))
      .visibleWhen(() -> this.layout.get() == PotionHud.Layout.HORIZONTAL);
   private final BooleanSetting right = this.add(new BooleanSetting("right", "Icons on right", false))
      .visibleWhen(() -> this.mode.get() != PotionHud.Mode.MINIMAL);
   private final EnumSetting<PotionHud.Filter> filter = this.add(new EnumSetting<>("filter", "Effects", PotionHud.Filter.ALL));
   private final BooleanSetting ambient = this.add(new BooleanSetting("ambient", "Include ambient effects", true))
      .describe("Includes ambient effects such as those applied by beacons.");
   private final EnumSetting<PotionHud.Sort> sort = this.add(new EnumSetting<>("sort", "Sort by", PotionHud.Sort.TIME));
   private final BooleanSetting reverse = this.add(new BooleanSetting("reverse", "Reverse order", false));
   private final SliderSetting maxRows = this.add(new SliderSetting("maxRows", "Maximum effects", 4.0, 1.0, 12.0, 1.0));
   private final BooleanSetting hideEmpty = this.add(new BooleanSetting("hideEmpty", "Hide when empty", true));
   private final BooleanSetting levels = this.add(new BooleanSetting("levels", "Show effect level", true));
   private final BooleanSetting timer = this.add(new BooleanSetting("timer", "Show timer", true));
   private final ColorSetting timeColor = this.add(new ColorSetting("timerColor", "Timer color", -3222304, false)).visibleWhen(this.timer::get);
   private final BooleanSetting bars = this.add(new BooleanSetting("bars", "Duration bars", false))
      .describe("Measured from the first observed duration or the last refresh.");
   private final ColorSetting barColor = this.add(new ColorSetting("barColor", "Bar color", -7426049, false)).visibleWhen(this.bars::get);
   private final SliderSetting warnAt = this.add(new SliderSetting("warning", "Warn below", 10.0, 0.0, 60.0, 1.0).suffix(" s"))
      .visibleWhen(() -> this.timer.get() || this.bars.get());
   private final ColorSetting warningColor = this.add(new ColorSetting("warningColor", "Warning color", -35185, false)).visibleWhen(this::warns);
   private final BooleanSetting blink = this.add(new BooleanSetting("blink", "Flash warning color", false)).visibleWhen(this::warns);
   private final ColorSetting harmfulColor = this.add(new ColorSetting("harmfulColor", "Harmful effect color", -25958, false))
      .visibleWhen(() -> (this.mode.get() != PotionHud.Mode.MINIMAL || this.levels.get()) && this.filter.get() != PotionHud.Filter.BENEFICIAL);
   private final PotionHud.Effect[] byId = new PotionHud.Effect[C_26934808.f_21633586.length];
   private final PotionHud.Effect[] sorted = new PotionHud.Effect[this.byId.length];
   private final PotionHud.Effect[] displayed = new PotionHud.Effect[this.byId.length];
   private PotionHud.Effect[] examples;
   private int tick;
   private int count;
   private int shown;
   private int overflow;
   private int columns;
   private int cellWidth;
   private int cellHeight;
   private int bodyHeight;
   private int iconSize;

   PotionHud() {
      super("potion_hud", "Potion Effects", "Track active effects, levels and time left.", Anchor.TOP_RIGHT, -0.01F, 0.03F);
   }

   private boolean warns() {
      return (this.timer.get() || this.bars.get()) && this.warnAt.getInt() > 0;
   }

   @Override
   void clearSession() {
      super.clearSession();
      this.tick = this.count = this.shown = 0;
      Arrays.fill(this.byId, null);
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.tick++;
      this.count = 0;

      for (C_30281404 effect : (Iterable<C_30281404>)player.m_90679760()) {
         int id = effect.m_18765928();
         C_26934808 potion = id >= 0 && id < this.byId.length ? C_26934808.f_21633586[id] : null;
         if (potion != null && (effect.m_58936292() > 0 || effect.m_60545402())) {
            PotionHud.Effect entry = this.byId[id];
            if (entry == null) {
               entry = this.byId[id] = new PotionHud.Effect(potion);
            }

            entry.sample(effect, this.tick);
            if ((this.ambient.get() || !effect.m_46679593()) && this.filter.get().matches(entry)) {
               this.insert(entry);
            }
         }
      }
   }

   private void insert(PotionHud.Effect entry) {
      int i;
      for (i = this.count++; i > 0 && this.compare(this.sorted[i - 1], entry) > 0; i--) {
         this.sorted[i] = this.sorted[i - 1];
      }

      this.sorted[i] = entry;
   }

   private int compare(PotionHud.Effect a, PotionHud.Effect b) {
      if (this.sort.get() == PotionHud.Sort.HARMFUL && a.harmful != b.harmful) {
         return a.harmful ? -1 : 1;
      } else {
         int order = this.sort.get() == PotionHud.Sort.NAME ? a.name.compareToIgnoreCase(b.name) : Integer.compare(a.duration, b.duration);
         return order == 0 ? Integer.compare(a.potion.f_00979005, b.potion.f_00979005) : order;
      }
   }

   private void preview() {
      if (this.examples == null) {
         this.examples = new PotionHud.Effect[]{
            new PotionHud.Effect(C_26934808.f_83121517, "Speed", 2, 84, 180),
            new PotionHud.Effect(C_26934808.f_20427533, "Regeneration", 1, 8, 30),
            new PotionHud.Effect(C_26934808.f_28356883, "Poison", 2, 12, 45)
         };
      }

      for (PotionHud.Effect effect : this.examples) {
         if (this.filter.get().matches(effect) && (this.filter.get() != PotionHud.Filter.ALL || !effect.harmful)) {
            this.insert(effect);
         }
      }
   }

   @Override
   boolean hasContent() {
      return this.shown > 0 || !this.hideEmpty.get();
   }

   @Override
   public void update(HudCanvas canvas) {
      if (!this.ready) {
         this.count = 0;
      }

      boolean preview = this.count == 0 && isEditorPreview() && this.hideEmpty.get();
      if (preview) {
         this.preview();
      }

      this.shown = Math.min(this.count, this.maxRows.getInt());
      this.overflow = this.count - this.shown;
      if (this.shown == 0) {
         this.getElement().setSize(canvas.textWidth("No active effects") + 8, canvas.fontHeight() + 8);
      } else {
         PotionHud.Mode style = this.mode.get();
         int font = canvas.fontHeight();
         this.iconSize = style == PotionHud.Mode.COMPACT ? 14 : 18;
         this.bodyHeight = this.iconSize;
         this.cellWidth = 0;
         boolean hasTimeBar = false;

         for (int i = 0; i < this.shown; i++) {
            PotionHud.Effect effect = this.displayed[i] = this.sorted[this.reverse.get() ? this.count - i - 1 : i];
            int time = this.timer.get() ? canvas.textWidth(effect.timer) : 0;
            int title = canvas.textWidth(effect.title(style, this.levels.get()));
            int w;
            if (style == PotionHud.Mode.MINIMAL) {
               w = Math.max(this.iconSize + (title > 0 ? title + 2 : 0), time);
               this.bodyHeight = Math.max(this.bodyHeight, Math.max(this.iconSize, font) + (time > 0 ? font + 1 : 0));
            } else if (style == PotionHud.Mode.COMPACT) {
               w = this.iconSize + 4 + title + (time > 0 ? time + 6 : 0);
               this.bodyHeight = Math.max(this.bodyHeight, font);
            } else {
               w = this.iconSize + 4 + Math.max(title, time);
               this.bodyHeight = Math.max(this.bodyHeight, time > 0 ? 2 * font + 1 : font);
            }

            this.cellWidth = Math.max(this.cellWidth, w);
            hasTimeBar |= !effect.infinite;
         }

         if (preview) {
            this.count = 0;
         }

         if (this.overflow > 0) {
            this.cellWidth = Math.max(this.cellWidth, canvas.textWidth(OVERFLOW[this.overflow]));
         }

         int entries = this.shown + (this.overflow > 0 ? 1 : 0);
         this.columns = this.layout.get() == PotionHud.Layout.HORIZONTAL ? Math.min(entries, this.perRow.getInt()) : 1;
         int rows = (entries + this.columns - 1) / this.columns;
         this.cellHeight = this.bodyHeight + (this.bars.get() && hasTimeBar ? 4 : 0);
         int lastHeight = this.overflow > 0 && this.columns == 1 ? font : this.cellHeight;
         this.getElement().setSize(8 + this.columns * this.cellWidth + (this.columns - 1) * 6, 8 + (rows - 1) * (this.cellHeight + 4) + lastHeight);
      }
   }

   @Override
   void drawContent(HudCanvas canvas) {
      if (this.shown == 0) {
         this.text(canvas, "No active effects", 4.0F, 4.0F, -4931887);
      } else {
         for (int i = 0; i < this.shown; i++) {
            int x = 4 + i % this.columns * (this.cellWidth + 6);
            int y = 4 + i / this.columns * (this.cellHeight + 4);
            this.drawEffect(canvas, this.displayed[i], x, y);
         }

         if (this.overflow > 0) {
            int x = 4 + this.shown % this.columns * (this.cellWidth + 6);
            int y = 4 + this.shown / this.columns * (this.cellHeight + 4);
            this.centered(
               canvas, OVERFLOW[this.overflow], x + this.cellWidth / 2.0F, y + (this.columns == 1 ? 0 : (this.bodyHeight - canvas.fontHeight()) / 2), -4931887
            );
         }
      }
   }

   private void drawEffect(HudCanvas canvas, PotionHud.Effect effect, int x, int y) {
      PotionHud.Mode style = this.mode.get();
      String title = effect.title(style, this.levels.get());
      int titleColor = effect.harmful ? this.harmfulColor.get() : this.textColor.get();
      boolean low = !effect.infinite && effect.duration < this.warnAt.getInt() * 20 && (!this.blink.get() || this.tick % 20 < 10);
      int timerColor = low ? this.warningColor.get() : this.timeColor.get();
      int font = canvas.fontHeight();
      int iconX;
      int iconY;
      if (style == PotionHud.Mode.MINIMAL) {
         int width = this.iconSize + (title.isEmpty() ? 0 : 2 + canvas.textWidth(title));
         iconX = x + (this.cellWidth - width) / 2;
         iconY = y;
         if (!title.isEmpty()) {
            this.text(canvas, title, iconX + this.iconSize + 2, y + (this.iconSize - font) / 2, titleColor);
         }

         if (this.timer.get()) {
            this.centered(canvas, effect.timer, x + this.cellWidth / 2.0F, y + this.bodyHeight - font, timerColor);
         }
      } else {
         boolean mirrored = this.right.get();
         iconX = mirrored ? x + this.cellWidth - this.iconSize : x;
         iconY = y + (this.bodyHeight - this.iconSize) / 2;
         int left = mirrored ? x : x + this.iconSize + 4;
         int end = mirrored ? x + this.cellWidth - this.iconSize - 4 : x + this.cellWidth;
         boolean stacked = style == PotionHud.Mode.STANDARD && this.timer.get();
         int top = y + (this.bodyHeight - (stacked ? font * 2 + 1 : font)) / 2;
         this.text(canvas, title, mirrored ? end - canvas.textWidth(title) : left, top, titleColor);
         if (this.timer.get()) {
            int tx = mirrored == stacked ? end - canvas.textWidth(effect.timer) : left;
            this.text(canvas, effect.timer, tx, stacked ? top + font + 1 : top, timerColor);
         }
      }

      if (effect.icon >= 0) {
         HudIcons.effect(canvas, effect.icon, iconX, iconY, this.iconSize);
      } else {
         this.centered(canvas, effect.harmful ? "-" : "+", iconX + this.iconSize / 2.0F, iconY + (this.iconSize - font) / 2, titleColor);
      }

      if (this.bars.get() && !effect.infinite) {
         meter(canvas, x, y + this.bodyHeight + 2, this.cellWidth, (float)effect.duration / effect.maximum, low ? this.warningColor.get() : this.barColor.get());
      }
   }

   static {
      for (int i = 1; i < OVERFLOW.length; i++) {
         OVERFLOW[i] = "+" + i;
      }
   }

   private static final class Effect {
      final C_26934808 potion;
      final boolean harmful;
      final int icon;
      String name;
      String withLevel;
      String level;
      String timer;
      int duration;
      int maximum;
      boolean infinite;
      private int amplifier = -1;
      private int lastTick;
      private int seconds = -1;

      Effect(C_26934808 potion) {
         this.potion = potion;
         this.harmful = potion.m_95943216();
         this.icon = potion.m_01022196() ? potion.m_23607442() : -1;
      }

      Effect(C_26934808 potion, String text, int strength, int remaining, int total) {
         this(potion);
         this.setName(text, strength);
         this.duration = remaining * 20;
         this.maximum = total * 20;
         this.timer = remaining / 60 + (remaining % 60 < 10 ? ":0" : ":") + remaining % 60;
      }

      String title(PotionHud.Mode mode, boolean showLevel) {
         if (mode == PotionHud.Mode.MINIMAL && this.icon >= 0) {
            return showLevel ? this.level : "";
         } else {
            return showLevel ? this.withLevel : this.name;
         }
      }

      void setName(String text, int strength) {
         this.name = text;
         this.level = strength > 0 && strength < PotionHud.ROMAN.length ? PotionHud.ROMAN[strength] : Integer.toString(strength);
         this.withLevel = this.name + " " + this.level;
      }

      void sample(C_30281404 effect, int tick) {
         boolean changed = this.lastTick != tick - 1 || effect.m_93377630() != this.amplifier;
         if (changed || tick % 20 == 0 || this.name == null) {
            this.amplifier = effect.m_93377630();
            this.setName(PvpHud.plain(C_38554624.m_54126296(this.potion.m_14916878())), this.amplifier + 1);
         }

         boolean unlimited = effect.m_60545402();
         int left = unlimited ? Integer.MAX_VALUE : effect.m_58936292();
         if (changed || left > this.duration || this.infinite != unlimited) {
            this.maximum = left;
         }

         int time = unlimited ? Integer.MAX_VALUE : left / 20;
         if (this.seconds != time) {
            this.timer = C_26934808.m_87033912(effect);
            this.seconds = time;
         }

         this.infinite = unlimited;
         this.duration = left;
         this.lastTick = tick;
      }
   }

   private static enum Filter {
      ALL("All effects"),
      BENEFICIAL("Beneficial"),
      HARMFUL("Harmful");

      private final String label;

      private Filter(String label) {
         this.label = label;
      }

      boolean matches(PotionHud.Effect effect) {
         return this == ALL || effect.harmful == (this == HARMFUL);
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Layout {
      VERTICAL,
      HORIZONTAL;

      @Override
      public String toString() {
         return this == VERTICAL ? "Vertical" : "Horizontal";
      }
   }

   private static enum Mode {
      STANDARD("Standard"),
      COMPACT("Compact"),
      MINIMAL("Minimal");

      private final String label;

      private Mode(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Sort {
      TIME("Time left"),
      NAME("Name"),
      HARMFUL("Harmful first");

      private final String label;

      private Sort(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
