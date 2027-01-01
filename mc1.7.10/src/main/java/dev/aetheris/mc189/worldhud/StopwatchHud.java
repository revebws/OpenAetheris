package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.KeySetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.client.Minecraft;

public final class StopwatchHud extends ReadoutHud {
   public final KeySetting startKey = this.add(new KeySetting("startKey", "Start and stop key", 0));
   public final KeySetting resetKey = this.add(new KeySetting("resetKey", "Reset key", 0)).describe("Stops it and goes back to zero.");
   private final EnumSetting<StopwatchHud.Precision> precision = this.add(new EnumSetting<>("precision", "Precision", StopwatchHud.Precision.TENTHS));
   private final BooleanSetting showLabel = this.addLabel(false);
   private final BooleanSetting hideAtZero = this.add(new BooleanSetting("hideAtZero", "Hide at zero", false))
      .describe("Shows it only once it has been started.");
   private boolean running;
   private long startedAt;
   private long counted;
   private long shownUnits = -1L;
   private StopwatchHud.Precision shownPrecision;
   private boolean shownLabel;

   StopwatchHud() {
      super("stopwatch", "Stopwatch", "Start, stop and reset it with keys.", Anchor.TOP_CENTER, 0.25F, -7686913);
      this.accentColor.visibleWhen(this.showLabel::get);
   }

   public void pressed(int code) {
      if (this.isEnabled()) {
         if (code == this.startKey.get()) {
            long now = System.nanoTime();
            if (this.running) {
               this.counted = this.counted + (now - this.startedAt);
            }

            this.startedAt = now;
            this.running = !this.running;
         }

         if (code == this.resetKey.get()) {
            this.running = false;
            this.counted = 0L;
         }
      }
   }

   public boolean isRunning() {
      return this.running;
   }

   public long elapsedNanos() {
      return this.counted + (this.running ? Math.max(0L, System.nanoTime() - this.startedAt) : 0L);
   }

   @Override
   protected void sample(Minecraft mc) {
      this.setAvailable(mc.f_26407825 != null && !Replay.active() && (!this.hideAtZero.get() || this.running || this.counted > 0L));
   }

   @Override
   protected void onDisable() {
      super.onDisable();
      this.running = false;
      this.counted = 0L;
   }

   @Override
   protected void refreshText() {
      StopwatchHud.Precision p = this.precision.get();
      long units = (this.hasData() ? this.elapsedNanos() : 83450000000L) / p.nanos;
      boolean label = this.showLabel.get();
      if (units != this.shownUnits || p != this.shownPrecision || label != this.shownLabel) {
         this.shownUnits = units;
         this.shownPrecision = p;
         this.shownLabel = label;
         this.setText(label ? "Stopwatch" : "", format(units, p.nanos), "");
      }
   }

   static String format(long units, long nanosPerUnit) {
      long perSecond = 1000000000L / nanosPerUnit;
      long seconds = units / perSecond;
      long hours = seconds / 3600L;
      long minutes = seconds / 60L % 60L;
      String text = (hours > 0L ? hours + ":" + two(minutes) : Long.toString(minutes)) + ":" + two(seconds % 60L);
      if (perSecond == 10L) {
         text = text + "." + units % 10L;
      } else if (perSecond == 100L) {
         text = text + "." + two(units % 100L);
      }

      return text;
   }

   private static String two(long value) {
      return value < 10L ? "0" + value : Long.toString(value);
   }

   private static enum Precision {
      SECONDS("Seconds", 1000000000L),
      TENTHS("Tenths", 100000000L),
      HUNDREDTHS("Hundredths", 10000000L);

      final String label;
      final long nanos;

      private Precision(String label, long nanos) {
         this.label = label;
         this.nanos = nanos;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
