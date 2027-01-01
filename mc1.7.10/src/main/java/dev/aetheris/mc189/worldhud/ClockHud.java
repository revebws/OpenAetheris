package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.mc189.replay.ReplayClock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import net.minecraft.client.Minecraft;

final class ClockHud extends ReadoutHud {
   private final EnumSetting<ClockHud.Zone> zone = this.add(new EnumSetting<>("zone", "Time source", ClockHud.Zone.LOCAL))
      .describe("World time follows the daylight cycle in the Overworld.");
   private final EnumSetting<ClockHud.Format> format = this.add(new EnumSetting<>("format", "Format", ClockHud.Format.HOURS_24));
   private final BooleanSetting seconds = this.add(new BooleanSetting("seconds", "Show seconds", false));
   private final EnumSetting<ClockHud.Date> date = this.add(new EnumSetting<>("date", "Date", ClockHud.Date.NONE))
      .visibleWhen(() -> this.zone.get() != ClockHud.Zone.WORLD);
   private final BooleanSetting dayNumber = this.add(new BooleanSetting("dayNumber", "Show day number", false))
      .describe("How many days have passed in this world, from day 1.")
      .visibleWhen(() -> this.zone.get() == ClockHud.Zone.WORLD);
   private final BooleanSetting zoneLabel = this.add(new BooleanSetting("zoneLabel", "Show source", true))
      .visibleWhen(() -> this.zone.get() != ClockHud.Zone.LOCAL);
   private final BooleanSetting localOffset = this.add(new BooleanSetting("localOffset", "Show UTC offset", false))
      .visibleWhen(() -> this.zone.get() == ClockHud.Zone.LOCAL);
   private long epochSecond;
   private long worldSecond;
   private long worldDay;
   private long shownDay;
   private long shownTime = Long.MIN_VALUE;
   private ClockHud.Format shownFormat;
   private ClockHud.Zone shownZone;
   private ClockHud.Date shownDate;
   private boolean shownSeconds;
   private boolean shownLabel;
   private boolean shownPreview;

   ClockHud() {
      super("clock", "Clock", "Show local time, UTC or the Overworld clock.", Anchor.MIDDLE_RIGHT, 0.29F, -4345866);
      this.accentColor
         .visibleWhen(() -> this.showSource() || (this.zone.get() == ClockHud.Zone.WORLD ? this.dayNumber.get() : this.date.get() != ClockHud.Date.NONE));
      this.zone.observe(() -> this.setAvailable(false));
   }

   private boolean showSource() {
      return this.zone.get() == ClockHud.Zone.LOCAL ? this.localOffset.get() : this.zoneLabel.get();
   }

   @Override
   protected void sample(Minecraft mc) {
      boolean hasWorldTime = this.zone.get() == ClockHud.Zone.WORLD && Navigation.visible(mc) && mc.f_26407825.f_00524883.m_30674582();
      this.setAvailable(this.zone.get() == ClockHud.Zone.WORLD ? hasWorldTime : mc.f_26407825 != null);
      if (hasWorldTime) {
         this.worldSecond = worldClockSeconds(mc.f_26407825.m_08839739());
         this.worldDay = 1L + Math.floorDiv(mc.f_26407825.m_08839739(), 24000L);
      } else {
         this.epochSecond = Math.floorDiv(ReplayClock.millis(), 1000L);
      }
   }

   static long worldClockSeconds(long ticks) {
      return (Math.floorMod(ticks, 24000L) + 6000L) % 24000L * 86400L / 24000L;
   }

   @Override
   protected void refreshText() {
      boolean preview = !this.hasData();
      boolean useSeconds = this.seconds.get();
      ClockHud.Zone source = this.zone.get();
      ClockHud.Date day = source == ClockHud.Zone.WORLD ? ClockHud.Date.NONE : this.date.get();
      long timestamp = preview ? 1781534702L : (source == ClockHud.Zone.WORLD ? this.worldSecond : this.epochSecond);
      long time = useSeconds ? timestamp : Math.floorDiv(timestamp, 60L);
      ClockHud.Format display = this.format.get();
      boolean label = this.showSource();
      long dayShown = source == ClockHud.Zone.WORLD && this.dayNumber.get() ? (preview ? 12L : this.worldDay) : 0L;
      if (time != this.shownTime
         || display != this.shownFormat
         || source != this.shownZone
         || useSeconds != this.shownSeconds
         || preview != this.shownPreview
         || day != this.shownDate
         || label != this.shownLabel
         || dayShown != this.shownDay) {
         this.shownDay = dayShown;
         this.shownTime = time;
         this.shownFormat = display;
         this.shownZone = source;
         this.shownDate = day;
         this.shownSeconds = useSeconds;
         this.shownPreview = preview;
         this.shownLabel = label;
         ZoneId clockZone = (ZoneId)(source == ClockHud.Zone.LOCAL ? ZoneId.systemDefault() : ZoneOffset.UTC);
         ZonedDateTime now = Instant.ofEpochSecond(timestamp).atZone(clockZone);
         DateTimeFormatter formatter = useSeconds ? display.second : display.minute;
         String var10000;
         if (!label) {
            var10000 = "";
         } else {
            switch (source) {
               case LOCAL:
                  var10000 = now.getOffset().equals(ZoneOffset.UTC) ? "UTC" : "UTC" + now.getOffset().getId();
                  break;
               case UTC:
                  var10000 = "UTC";
                  break;
               case WORLD:
                  var10000 = "World";
                  break;
               default:
                  throw new MatchException(null, null);
            }
         }

         String suffix = var10000;
         this.setText(dayShown > 0L ? "Day " + dayShown : (day == ClockHud.Date.NONE ? "" : day.formatter.format(now)), formatter.format(now), suffix);
      }
   }

   private static enum Date {
      NONE("Off", ""),
      WEEKDAY("Weekday", "EEE"),
      SHORT("Month and day", "MMM d"),
      LONG("Weekday and date", "EEE, MMM d"),
      ISO("Year-month-day", "uuuu-MM-dd");

      final String label;
      final DateTimeFormatter formatter;

      private Date(String label, String pattern) {
         this.label = label;
         this.formatter = DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH);
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Format {
      HOURS_24("24-hour", "HH:mm", "HH:mm:ss"),
      HOURS_12("12-hour", "h:mm a", "h:mm:ss a");

      final String label;
      final DateTimeFormatter minute;
      final DateTimeFormatter second;

      private Format(String label, String minute, String second) {
         this.label = label;
         this.minute = DateTimeFormatter.ofPattern(minute, Locale.ENGLISH);
         this.second = DateTimeFormatter.ofPattern(second, Locale.ENGLISH);
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Zone {
      LOCAL("Local time"),
      UTC("UTC"),
      WORLD("World time");

      final String label;

      private Zone(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
