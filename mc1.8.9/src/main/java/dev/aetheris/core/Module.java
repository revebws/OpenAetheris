package dev.aetheris.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import dev.aetheris.core.setting.KeySetting;
import java.util.List;

public class Module extends SettingsGroup {
   private final Category category;
   private boolean enabled;
   private boolean favorite;
   private final boolean defaultEnabled;
   public final KeySetting toggleKey = new KeySetting("toggleKey", "Toggle key", 0).describe("Turns the module on and off in game. Backspace clears it.");

   public Module(String id, String name, String description, Category category, boolean defaultEnabled) {
      super(id, name, description);
      this.category = category;
      this.defaultEnabled = defaultEnabled;
      this.enabled = defaultEnabled;
      this.toggleKey.setChangeListener(this::changed);
   }

   public final Category getCategory() {
      return this.category;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final boolean isDefaultEnabled() {
      return this.defaultEnabled;
   }

   public final void setEnabled(boolean value) {
      if (value != this.enabled) {
         this.enabled = value;
         if (value) {
            this.onEnable();
         } else {
            this.onDisable();
         }

         this.changed();
      }
   }

   public final boolean isFavorite() {
      return this.favorite;
   }

   public final void setFavorite(boolean value) {
      if (value != this.favorite) {
         this.favorite = value;
         this.changed();
      }
   }

   public final void toggle() {
      this.setEnabled(!this.enabled);
   }

   public List<String> sent(JsonObject state) {
      return List.of();
   }

   public void keepSent(JsonObject state, JsonObject from) {
   }

   protected void onEnable() {
   }

   protected void onDisable() {
   }

   @Override
   public void resetSettings() {
      super.resetSettings();
      this.toggleKey.reset();
      this.setEnabled(this.defaultEnabled);
   }

   @Override
   public void save(JsonObject out) {
      out.addProperty("enabled", this.enabled);
      if (this.favorite) {
         out.addProperty("favorite", true);
      }

      if (this.toggleKey.get() != 0) {
         out.add("toggleKey", this.toggleKey.toJson());
      }

      super.save(out);
   }

   @Override
   public void apply(JsonObject in) {
      super.apply(in);
      this.toggleKey.apply((JsonElement)(in.has("toggleKey") ? in.get("toggleKey") : new JsonPrimitive(0)));
      JsonElement e = in.get("enabled");
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()) {
         this.setEnabled(e.getAsBoolean());
      }
   }

   public void saveState(JsonObject out) {
   }

   public void loadState(JsonObject in) {
   }

   @Override
   public void load(JsonObject in) {
      JsonElement e = in.get("enabled");
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()) {
         this.enabled = e.getAsBoolean();
      }

      JsonElement f = in.get("favorite");
      this.favorite = f != null && f.isJsonPrimitive() && f.getAsJsonPrimitive().isBoolean() && f.getAsBoolean();
      if (in.has("toggleKey")) {
         this.toggleKey.load(in.get("toggleKey"));
      }

      super.load(in);
   }
}
