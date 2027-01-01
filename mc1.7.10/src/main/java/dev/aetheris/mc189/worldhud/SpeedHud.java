package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_57778754;

final class SpeedHud extends ReadoutHud {
   private static final int MAX_SAMPLES = 20;
   private static final int[] FACTOR = new int[]{1, 10, 100, 1000};
   private final EnumSetting<SpeedHud.Unit> unit = this.add(new EnumSetting<>("unit", "Unit", SpeedHud.Unit.PER_SECOND));
   private final BooleanSetting showUnit = this.add(new BooleanSetting("showUnit", "Show unit", true));
   private final SliderSetting precision = this.add(new SliderSetting("precision", "Decimal places", 2.0, 0.0, 3.0, 1.0));
   private final BooleanSetting includeVertical = this.add(new BooleanSetting("vertical", "Include vertical movement", false));
   private final BooleanSetting hideIdle = this.add(new BooleanSetting("hideIdle", "Hide while standing still", false));
   private final SliderSetting window = this.add(new SliderSetting("window", "Average window", 3.0, 1.0, 20.0, 1.0).suffix(" ticks"))
      .describe("Average the distance traveled over recent client ticks. Set to 1 for the latest tick.");
   private final BooleanSetting showMeter = this.add(new BooleanSetting("meter", "Speed meter", true));
   private final BooleanSetting graph = this.add(new BooleanSetting("graph", "Show as history", false))
      .visibleWhen(this.showMeter::get)
      .describe("Plot the last 32 client ticks.");
   private final SliderSetting meterMax = this.add(new SliderSetting("meterMax", "Full scale", 10.0, 1.0, 100.0, 1.0).suffix(" BPS"))
      .visibleWhen(this.showMeter::get);
   private final double[] samples = new double[20];
   private final ReadoutHud.History history = new ReadoutHud.History();
   private int nextSample;
   private int sampleCount;
   private double speed;
   private C_34399650 world;
   private C_57778754 player;
   private double x;
   private double y;
   private double z;
   private SpeedHud.Unit displayedUnit;
   private int displayedPrecision;
   private boolean displayedSymbol;
   private long displayedSpeed;

   SpeedHud() {
      super("speed", "Movement Speed", "Measure your movement in blocks per second, blocks per tick, km/h or mph.", Anchor.MIDDLE_LEFT, 0.5F, -7937857);
      this.accentColor.visibleWhen(() -> this.showUnit.get() || this.showMeter.get());
      this.includeVertical.observe(this::reset);
      this.window.observe(this.history::clear);
      this.meterMax.observe(this.history::clear);
   }

   @Override
   protected void sample(Minecraft mc) {
      C_57778754 current = mc.f_28396371;
      C_34399650 level = mc.f_26407825;
      if (level != null && current != null) {
         double dx = current.f_78826675 - this.x;
         double dy = current.f_31030949 - this.y;
         double dz = current.f_97691941 - this.z;
         double planar = dx * dx + dz * dz;
         double distance = planar + dy * dy;
         if (this.world == level && this.player == current && !mc.m_67869219() && Double.isFinite(distance) && !(distance > 64.0)) {
            this.samples[this.nextSample] = Math.sqrt(this.includeVertical.get() ? distance : planar);
            this.nextSample = (this.nextSample + 1) % 20;
            this.sampleCount = Math.min(20, this.sampleCount + 1);
            int count = Math.min(this.window.getInt(), this.sampleCount);
            double total = 0.0;

            for (int i = 1; i <= count; i++) {
               total += this.samples[(this.nextSample + 20 - i) % 20];
            }

            this.speed = total / count;
            this.history.push((float)(this.speed * 20.0 / this.meterMax.get()));
         } else {
            this.reset();
         }

         this.world = level;
         this.player = current;
         this.x = current.f_78826675;
         this.y = current.f_31030949;
         this.z = current.f_97691941;
         this.setAvailable(!this.hideIdle.get() || this.speed > 1.0E-6);
      } else {
         this.reset();
         this.setAvailable(false);
      }
   }

   private void reset() {
      this.world = null;
      this.player = null;
      this.nextSample = 0;
      this.sampleCount = 0;
      this.speed = 0.0;
      this.history.clear();
   }

   @Override
   protected void onDisable() {
      super.onDisable();
      this.reset();
   }

   private double displayed() {
      return this.hasData() ? this.speed : 0.283;
   }

   @Override
   protected void refreshText() {
      SpeedHud.Unit display = this.unit.get();
      int places = this.precision.getInt();
      long digits = Math.round(this.displayed() * display.multiplier * FACTOR[places]);
      if (display != this.displayedUnit || places != this.displayedPrecision || digits != this.displayedSpeed || this.showUnit.get() != this.displayedSymbol) {
         this.displayedUnit = display;
         this.displayedPrecision = places;
         this.displayedSpeed = digits;
         this.displayedSymbol = this.showUnit.get();
         this.setText("", decimal(digits, places), this.displayedSymbol ? display.symbol : "");
      }
   }

   @Override
   protected float meter() {
      return this.showMeter.get() ? (float)(this.displayed() * 20.0 / this.meterMax.get()) : -1.0F;
   }

   @Override
   protected ReadoutHud.History history() {
      return this.showMeter.get() && this.graph.get() ? this.history : null;
   }

   private static enum Unit {
      PER_SECOND("Blocks per second", "BPS", 20.0),
      PER_TICK("Blocks per tick", "BPT", 1.0),
      KM_H("km/h", "km/h", 72.0),
      MPH("mph", "mph", 44.73872584108805);

      final String label;
      final String symbol;
      final double multiplier;

      private Unit(String label, String symbol, double multiplier) {
         this.label = label;
         this.symbol = symbol;
         this.multiplier = multiplier;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
