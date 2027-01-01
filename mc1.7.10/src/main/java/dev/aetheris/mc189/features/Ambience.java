package dev.aetheris.mc189.features;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.replay.Replay;
import net.minecraft.unmapped.C_64041439;

public final class Ambience extends Module {
   public final BooleanSetting setTime = this.add(new BooleanSetting("setTime", "Change the time", true));
   public final SliderSetting time = this.add(new SliderSetting("time", "Time of day", 6000.0, 0.0, 23500.0, 500.0).valueText(Ambience::clock))
      .describe("6:00 is sunrise, 12:00 noon, 18:00 sunset.")
      .visibleWhen(this.setTime::get);
   public final EnumSetting<Ambience.Weather> weather = this.add(new EnumSetting<>("weather", "Weather", Ambience.Weather.WORLD))
      .describe("Rain and snow fall in every biome. The Rain and snow video setting has to be on to see them.");
   private int paused;

   public Ambience() {
      super("ambience", "Ambience", "Pick the time of day and the weather on your screen.", Category.VISUAL, false);
   }

   static String clock(double ticks) {
      int minutes = (int)Math.round((ticks / 1000.0 + 6.0) % 24.0 * 60.0);
      return String.format("%d:%02d", minutes / 60 % 24, minutes % 60);
   }

   public void pause() {
      this.paused++;
   }

   public void resume() {
      this.paused--;
   }

   public long time() {
      if (this.paused != 0) {
         return -1L;
      } else {
         long recording = Replay.timeOfDay();
         return recording >= 0L ? recording : (this.isEnabled() && this.setTime.get() ? (long)this.time.get() : -1L);
      }
   }

   public long timeIn(C_64041439 world) {
      long now = world.m_08839739();
      long shown = this.time();
      return shown < 0L ? now : Math.floorDiv(now, 24000L) * 24000L + shown;
   }

   public Ambience.Weather weather() {
      if (this.paused != 0) {
         return Ambience.Weather.WORLD;
      } else {
         switch (Replay.weather()) {
            case CLEAR:
               return Ambience.Weather.CLEAR;
            case RAIN:
               return Ambience.Weather.RAIN;
            case SNOW:
               return Ambience.Weather.SNOW;
            default:
               return this.isEnabled() ? this.weather.get() : Ambience.Weather.WORLD;
         }
      }
   }

   public boolean falls() {
      Ambience.Weather w = this.weather();
      return w == Ambience.Weather.RAIN || w == Ambience.Weather.SNOW;
   }

   public float temperature() {
      return this.weather() == Ambience.Weather.SNOW ? 0.0F : 1.0F;
   }

   @Override
   public void load(JsonObject in) {
      super.load(upgraded(in));
   }

   @Override
   public void apply(JsonObject in) {
      super.apply(upgraded(in));
   }

   static JsonObject upgraded(JsonObject in) {
      JsonElement values = in.get("settings");
      if (values != null && values.isJsonObject()) {
         JsonObject settings = values.getAsJsonObject();
         JsonElement clear = settings.get("clear");
         if (!settings.has("weather") && clear != null && clear.isJsonPrimitive()) {
            JsonObject newer = new JsonObject();
            settings.entrySet().forEach(e -> newer.add(e.getKey(), e.getValue()));
            newer.addProperty("weather", (clear.getAsBoolean() ? Ambience.Weather.CLEAR : Ambience.Weather.WORLD).name());
            JsonObject out = new JsonObject();
            in.entrySet().forEach(e -> out.add(e.getKey(), e.getValue()));
            out.add("settings", newer);
            return out;
         } else {
            return in;
         }
      } else {
         return in;
      }
   }

   public static enum Weather {
      WORLD("As in the world"),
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
