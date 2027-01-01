package dev.aetheris.core;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import dev.aetheris.core.setting.Setting;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class SettingsGroup {
   private final String id;
   private final String name;
   private final String description;
   private final List<Setting<?>> settings = new ArrayList<>();
   private final List<Setting<?>> settingsView = Collections.unmodifiableList(this.settings);
   private Runnable changeListener = () -> {};

   public SettingsGroup(String id, String name, String description) {
      this.id = id;
      this.name = name;
      this.description = description;
   }

   public final String getId() {
      return this.id;
   }

   public final String getName() {
      return this.name;
   }

   public final String getDescription() {
      return this.description;
   }

   public final List<Setting<?>> getSettings() {
      return this.settingsView;
   }

   protected final <S extends Setting<?>> S add(S setting) {
      this.settings.add(setting);
      setting.setChangeListener(() -> this.changeListener.run());
      return setting;
   }

   public final void setChangeListener(Runnable listener) {
      this.changeListener = listener == null ? () -> {} : listener;
   }

   protected final void changed() {
      this.changeListener.run();
   }

   public final void resetValues() {
      for (Setting<?> s : this.settings) {
         s.reset();
      }
   }

   public void resetSettings() {
      this.resetValues();
   }

   public void save(JsonObject out) {
      JsonObject values = new JsonObject();

      for (Setting<?> s : this.settings) {
         values.add(s.getId(), s.toJson());
      }

      out.add("settings", values);
   }

   public void apply(JsonObject in) {
      JsonElement values = in.get("settings");
      if (values != null && values.isJsonObject()) {
         JsonObject obj = values.getAsJsonObject();

         for (Setting<?> s : this.settings) {
            if (obj.has(s.getId())) {
               s.apply(obj.get(s.getId()));
            }
         }
      }
   }

   public void load(JsonObject in) {
      JsonElement values = in.get("settings");
      if (values != null && values.isJsonObject()) {
         JsonObject obj = values.getAsJsonObject();

         for (Setting<?> s : this.settings) {
            if (obj.has(s.getId())) {
               s.load(obj.get(s.getId()));
            }
         }
      }
   }
}
