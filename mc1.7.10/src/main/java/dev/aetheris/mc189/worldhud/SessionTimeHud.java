package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.replay.Playtime;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_05587068;

final class SessionTimeHud extends ReadoutHud {
   private static final long MS = 1000000L;
   private final EnumSetting<SessionTimeHud.Scope> scope = this.add(new EnumSetting<>("scope", "Count from", SessionTimeHud.Scope.JOIN))
      .describe("Since launch adds up time spent in worlds, excluding the main menu.");
   private final EnumSetting<SessionTimeHud.Format> format = this.add(new EnumSetting<>("format", "Format", SessionTimeHud.Format.CLOCK));
   private final BooleanSetting showSeconds = this.add(new BooleanSetting("seconds", "Show seconds", true))
      .visibleWhen(() -> this.format.get() != SessionTimeHud.Format.MINUTES);
   private final BooleanSetting showLabel = this.addLabel(true);
   private final BooleanSetting multiplayerOnly = this.add(new BooleanSetting("multiplayerOnly", "Multiplayer only", false));
   private final BooleanSetting pause = this.add(new BooleanSetting("pause", "Exclude paused time", true)).visibleWhen(() -> !this.multiplayerOnly.get());
   private final BooleanSetting goal = this.add(new BooleanSetting("goal", "Time goal bar", false));
   private final SliderSetting minutes = this.add(new SliderSetting("goalMinutes", "Time goal", 60.0, 5.0, 360.0, 5.0).suffix(" min"))
      .visibleWhen(this.goal::get);
   private C_05587068 connection;
   private long lastSample;
   private boolean wasPaused;
   private boolean onServer;
   private long session;
   private long sessionPaused;
   private long total;
   private long totalPaused;
   private long multiplayer;
   private long elapsed;
   private SessionTimeHud.Format shownFormat;
   private long shownValue = -1L;
   private boolean shownLabel;
   private boolean shownSeconds;

   SessionTimeHud() {
      super("sessiontime", "Playtime", "Track time in this session or across worlds since launch.", Anchor.MIDDLE_RIGHT, 0.43F, -7153968);
      this.accentColor.visibleWhen(() -> this.showLabel.get() || this.format.get() == SessionTimeHud.Format.MINUTES || this.goal.get());
   }

   @Override
   void tick(Minecraft mc) {
      boolean played = !Replay.active() && mc.f_26407825 != null && mc.f_28396371 != null && mc.f_28396371.f_64157656 != null;
      if (played) {
         this.count(mc.f_28396371.f_64157656.m_35397109(), !mc.m_10057689(), mc.m_67869219(), System.nanoTime());
      } else {
         this.connection = null;
      }

      super.tick(mc);
   }

   void count(C_05587068 current, boolean server, boolean paused, long now) {
      if (this.connection != current) {
         this.connection = current;
         this.session = this.sessionPaused = 0L;
      } else {
         long delta = now - this.lastSample;
         this.session += delta;
         this.total += delta;
         if (server) {
            this.multiplayer += delta;
         } else if (this.wasPaused) {
            this.sessionPaused += delta;
            this.totalPaused += delta;
         }
      }

      this.lastSample = now;
      this.wasPaused = paused;
      this.onServer = server;
   }

   Playtime counted(long now) {
      long since = this.connection == null ? 0L : now - this.lastSample;
      return new Playtime(
         this.connection == null ? 0L : (this.session + since) / 1000000L,
         this.connection == null ? 0L : this.sessionPaused / 1000000L,
         (this.total + since) / 1000000L,
         this.totalPaused / 1000000L,
         (this.multiplayer + (this.onServer ? since : 0L)) / 1000000L
      );
   }

   @Override
   protected void sample(Minecraft mc) {
      Playtime p = Replay.active()
         ? Replay.playtime(this.scope.get() == SessionTimeHud.Scope.JOIN)
         : (this.connection == null ? null : this.counted(this.lastSample));
      this.setAvailable(p != null && (!this.multiplayerOnly.get() || !Replay.singleplayer(mc.m_10057689())));
      if (p != null) {
         boolean played = this.pause.get();
         this.elapsed = (
               this.scope.get() == SessionTimeHud.Scope.JOIN
                  ? p.session() - (played ? p.sessionPaused() : 0L)
                  : (this.multiplayerOnly.get() ? p.multiplayer() : p.total() - (played ? p.totalPaused() : 0L))
            )
            / 1000L;
      }
   }

   @Override
   protected void refreshText() {
      long seconds = this.hasData() ? this.elapsed : 5048L;
      SessionTimeHud.Format display = this.format.get();
      boolean withSeconds = this.showSeconds.get() && display != SessionTimeHud.Format.MINUTES;
      long value = withSeconds ? seconds : seconds / 60L;
      boolean label = this.showLabel.get();
      if (display != this.shownFormat || value != this.shownValue || label != this.shownLabel || this.shownSeconds != withSeconds) {
         this.shownFormat = display;
         this.shownValue = value;
         this.shownLabel = label;
         this.shownSeconds = withSeconds;
         long hours = seconds / 3600L;
         long mins = seconds / 60L % 60L;
         long remainder = seconds % 60L;

         String text = switch (display) {
            case CLOCK -> twoDigits(hours) + ":" + twoDigits(mins) + (withSeconds ? ":" + twoDigits(remainder) : "");
            case COMPACT -> (hours > 0L ? hours + "h " : "") + mins + "m" + (withSeconds ? " " + twoDigits(remainder) + "s" : "");
            case MINUTES -> Long.toString(value);
         };
         this.setText(label ? "Playtime" : "", text, display == SessionTimeHud.Format.MINUTES ? "min" : "");
      }
   }

   @Override
   protected float meter() {
      return this.goal.get() ? (float)(this.hasData() ? this.elapsed : 5048L) / (this.minutes.getFloat() * 60.0F) : -1.0F;
   }

   private static String twoDigits(long value) {
      return value < 10L ? "0" + value : Long.toString(value);
   }

   private static enum Format {
      CLOCK("01:24:08"),
      COMPACT("1h 24m 08s"),
      MINUTES("84 min");

      final String label;

      private Format(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Scope {
      JOIN("Current session"),
      LAUNCH("Since launch");

      final String label;

      private Scope(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
