package dev.aetheris.replay;

import dev.aetheris.core.RecordingSettings;
import dev.aetheris.core.SettingsGroup;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class ViewChoice extends SettingsGroup {
   private static final int STEP = 250;
   public final EnumSetting<ViewChoice.Camera> camera = this.add(new EnumSetting<>("camera", "Camera", ViewChoice.Camera.RECORDED));
   public final SliderSetting time = this.add(new SliderSetting("time", "Time", -250.0, -250.0, 23750.0, 250.0).valueText(ViewChoice::clock));
   public final EnumSetting<ViewChoice.Weather> weather = this.add(new EnumSetting<>("weather", "Weather", ViewChoice.Weather.RECORDED));
   public final EnumSetting<RecordingSettings.Hud> hud = this.add(new EnumSetting<>("hud", "HUD", RecordingSettings.Hud.AS_RECORDED));
   public final BooleanSetting menus = this.add(new BooleanSetting("menus", "Opened menus", true))
      .describe("The inventory, chests and the chat where the player had them open.");
   public final BooleanSetting pointer = this.add(new BooleanSetting("pointer", "Mouse pointer", true))
      .visibleWhen(this.menus::get)
      .describe("Where the player's mouse was in the opened menus.");
   public final BooleanSetting hand = this.add(new BooleanSetting("hand", "Hand", true));
   public final BooleanSetting names = this.add(new BooleanSetting("names", "Name tags", true));

   public ViewChoice() {
      super("view", "View", "How a recording is looked at.");
   }

   static String clock(double ticks) {
      if (ticks < 0.0) {
         return "As recorded";
      } else {
         int minutes = (int)Math.round((ticks / 1000.0 + 6.0) % 24.0 * 60.0);
         return String.format(Locale.ROOT, "%d:%02d", minutes / 60 % 24, minutes % 60);
      }
   }

   public long timeOfDay() {
      return this.time.get() < 0.0 ? -1L : (long)this.time.get();
   }

   public int perspective(int recorded, boolean others) {
      ViewChoice.Camera c = this.camera.get();
      return c == ViewChoice.Camera.RECORDED ? (others ? 0 : recorded) : c.ordinal() - 1;
   }

   public boolean asRecorded() {
      return this.getSettings().stream().allMatch(s -> s.isDefault());
   }

   public String line(String watched) {
      List<String> parts = new ArrayList<>();
      if (watched != null) {
         parts.add(watched);
      }

      if (this.camera.get() != ViewChoice.Camera.RECORDED) {
         parts.add(this.camera.get().toString().toLowerCase(Locale.ROOT));
      }

      if (this.timeOfDay() >= 0L) {
         parts.add(clock(this.time.get()));
      }

      if (this.weather.get() != ViewChoice.Weather.RECORDED) {
         parts.add(this.weather.get().toString().toLowerCase(Locale.ROOT));
      }

      if (watched == null && this.hud.get() == RecordingSettings.Hud.HIDDEN) {
         parts.add("no HUD");
      }

      if (watched == null && !this.menus.get()) {
         parts.add("no menus");
      }

      if (watched == null && this.menus.get() && !this.pointer.get()) {
         parts.add("no pointer");
      }

      if (!this.hand.get()) {
         parts.add("no hand");
      }

      if (!this.names.get()) {
         parts.add("no name tags");
      }

      return String.join(", ", parts);
   }

   public static enum Camera {
      RECORDED("As recorded"),
      EYES("First person"),
      BEHIND("From behind"),
      FRONT("From the front");

      private final String label;

      private Camera(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   public static enum Weather {
      RECORDED("As recorded"),
      CLEAR("Clear"),
      RAIN("Rain"),
      SNOW("Snow");

      private final String label;

      private Weather(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
