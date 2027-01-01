package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.mc189.replay.ReplayClock;
import dev.aetheris.module.TickRate;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_34399650;

public final class TpsHud extends ReadoutHud {
   private static final int[] FACTOR = new int[]{1, 10, 100};
   private static TpsHud instance;
   private final SliderSetting window = this.add(new SliderSetting("window", "Average over", 10.0, 2.0, 60.0, 1.0).suffix(" s"))
      .describe("Servers send their time once a second. A shorter time shows lag sooner, but jumps more.");
   private final SliderSetting precision = this.add(new SliderSetting("precision", "Decimal places", 1.0, 0.0, 2.0, 1.0));
   private final BooleanSetting showLabel = this.addLabel(true);
   private final BooleanSetting warning = this.add(new BooleanSetting("warning", "Highlight low TPS", true));
   private final SliderSetting threshold = this.add(new SliderSetting("threshold", "Warning below", 15.0, 1.0, 20.0, 0.5).suffix(" TPS"))
      .visibleWhen(this.warning::get);
   private final ColorSetting warningColor = this.add(new ColorSetting("warningColor", "Warning color", -26754, false)).visibleWhen(this.warning::get);
   private final TickRate rate = new TickRate();
   private C_34399650 world;
   private double tps = -1.0;
   private long shownDigits = -1L;
   private int shownPlaces;
   private boolean shownLabel;

   TpsHud() {
      super("tps", "TPS", "Show how many ticks a second the server manages. 20 is full speed.", Anchor.TOP_LEFT, 0.18F, -6564226);
      this.accentColor.visibleWhen(this.showLabel::get);
      instance = this;
   }

   public static void received(C_34399650 world, long ticks) {
      TpsHud hud = instance;
      if (hud != null && hud.isEnabled() && world != null) {
         if (hud.world != world) {
            hud.reset();
            hud.world = world;
         }

         hud.rate.update(ticks, ReplayClock.nanos());
      }
   }

   public double value() {
      return this.hasData() ? this.tps : -1.0;
   }

   @Override
   protected void sample(Minecraft mc) {
      if (mc.f_26407825 == null || mc.f_26407825 != this.world) {
         this.reset();
      } else if (mc.m_67869219()) {
         this.rate.clear();
      } else {
         double now = this.rate.get(ReplayClock.nanos(), (long)(this.window.get() * 1.0E9));
         this.tps = now == -1.0 ? this.tps : now;
      }

      this.setAvailable(this.tps != -1.0);
   }

   private void reset() {
      this.world = null;
      this.rate.clear();
      this.tps = -1.0;
   }

   @Override
   protected void onDisable() {
      super.onDisable();
      this.reset();
   }

   private double displayed() {
      return this.hasData() ? this.tps : 19.8;
   }

   @Override
   protected void refreshText() {
      int places = this.precision.getInt();
      long digits = Math.round(this.displayed() * FACTOR[places]);
      boolean label = this.showLabel.get();
      if (digits != this.shownDigits || places != this.shownPlaces || label != this.shownLabel) {
         this.shownDigits = digits;
         this.shownPlaces = places;
         this.shownLabel = label;
         this.setText(label ? "TPS" : "", decimal(digits, places), "");
      }
   }

   @Override
   protected int valueColor() {
      return this.warning.get() && this.displayed() < this.threshold.get() ? this.warningColor.get() : super.valueColor();
   }
}
