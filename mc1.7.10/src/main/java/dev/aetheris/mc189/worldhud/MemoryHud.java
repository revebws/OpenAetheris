package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;

final class MemoryHud extends ReadoutHud {
   private final EnumSetting<MemoryHud.Format> format = this.add(new EnumSetting<>("format", "Format", MemoryHud.Format.PERCENT));
   private final EnumSetting<MemoryHud.Unit> unit = this.add(new EnumSetting<>("unit", "Unit", MemoryHud.Unit.MIB))
      .visibleWhen(() -> this.format.get() != MemoryHud.Format.PERCENT);
   private final BooleanSetting showLabel = this.addLabel(true);
   private final BooleanSetting showMeter = this.add(new BooleanSetting("meter", "Usage meter", true));
   private final BooleanSetting graph = this.add(new BooleanSetting("graph", "Show as history", false))
      .visibleWhen(this.showMeter::get)
      .describe("Plot used heap over the last 16 seconds.");
   private final BooleanSetting warning = this.add(new BooleanSetting("warning", "Highlight high usage", true));
   private final SliderSetting threshold = this.add(new SliderSetting("threshold", "Warning threshold", 85.0, 50.0, 100.0, 1.0).suffix("%"))
      .visibleWhen(this.warning::get);
   private final ColorSetting warningColor = this.add(new ColorSetting("warningColor", "Warning color", -26754, false)).visibleWhen(this.warning::get);
   private final ReadoutHud.History history = new ReadoutHud.History();
   private long used;
   private long limit;
   private int remainingTicks;
   private MemoryHud.Format shownFormat;
   private MemoryHud.Unit shownUnit;
   private long shownUsed = -1L;
   private long shownLimit = -1L;
   private boolean shownLabel;

   MemoryHud() {
      super("memory", "Memory", "Show the Java heap in use or the space remaining before its limit.", Anchor.MIDDLE_RIGHT, 0.57F, -6176516);
      this.accentColor.visibleWhen(() -> this.showLabel.get() || this.showMeter.get() || this.format.get() != MemoryHud.Format.PERCENT);
   }

   @Override
   protected void sample(Minecraft mc) {
      if (mc.f_26407825 != null && !Replay.active()) {
         if (!this.hasData() || --this.remainingTicks <= 0) {
            Runtime runtime = Runtime.getRuntime();
            this.limit = runtime.maxMemory();
            this.used = Math.max(0L, Math.min(this.limit, runtime.totalMemory() - runtime.freeMemory()));
            this.setAvailable(this.limit > 0L);
            if (this.hasData()) {
               this.history.push(this.usage());
            }

            this.remainingTicks = 10;
         }
      } else {
         this.setAvailable(false);
         this.history.clear();
      }
   }

   @Override
   protected void onDisable() {
      super.onDisable();
      this.history.clear();
   }

   private float usage() {
      return this.hasData() ? (float)((double)this.used / this.limit) : 0.31F;
   }

   @Override
   protected void refreshText() {
      MemoryHud.Format display = this.format.get();
      MemoryHud.Unit scale = this.unit.get();
      boolean label = this.showLabel.get();
      long current = this.hasData() ? this.used : 665845760L;
      long max = this.hasData() ? this.limit : 2147483648L;
      long value = display == MemoryHud.Format.PERCENT
         ? Math.round(this.usage() * 100.0F)
         : scale.measure(display == MemoryHud.Format.FREE ? max - current : current);
      long maximum = display == MemoryHud.Format.USED_LIMIT ? scale.measure(max) : 0L;
      if (display != this.shownFormat || value != this.shownUsed || maximum != this.shownLimit || label != this.shownLabel || scale != this.shownUnit) {
         this.shownFormat = display;
         this.shownUnit = scale;
         this.shownUsed = value;
         this.shownLimit = maximum;
         this.shownLabel = label;

         String text = switch (display) {
            case PERCENT -> value + "%";
            case USED, FREE -> scale.format(value);
            case USED_LIMIT -> scale.format(value) + " / " + scale.format(maximum);
         };
         this.setText(label ? (display == MemoryHud.Format.FREE ? "Free" : "Heap") : "", text, display == MemoryHud.Format.PERCENT ? "" : scale.label);
      }
   }

   private boolean highUsage() {
      return this.warning.get() && this.usage() * 100.0F >= this.threshold.get();
   }

   @Override
   protected int valueColor() {
      return this.highUsage() ? this.warningColor.get() : super.valueColor();
   }

   @Override
   protected int labelColor() {
      return this.highUsage() ? this.warningColor.get() : super.labelColor();
   }

   @Override
   protected float meter() {
      return this.showMeter.get() ? this.usage() : -1.0F;
   }

   @Override
   protected ReadoutHud.History history() {
      return this.showMeter.get() && this.graph.get() ? this.history : null;
   }

   private static enum Format {
      PERCENT("Percent used"),
      USED("Used"),
      USED_LIMIT("Used / maximum"),
      FREE("Headroom");

      final String label;

      private Format(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Unit {
      MIB("MiB"),
      GIB("GiB");

      final String label;

      private Unit(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }

      long measure(long bytes) {
         return this == MIB ? bytes >> 20 : Math.round(bytes / 1.073741824E9 * 100.0);
      }

      String format(long value) {
         return WorldHud.decimal(value, this == MIB ? 0 : 2);
      }
   }
}
