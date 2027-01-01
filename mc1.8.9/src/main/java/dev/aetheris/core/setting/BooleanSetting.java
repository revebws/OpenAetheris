package dev.aetheris.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class BooleanSetting extends Setting<BooleanSetting> {
   private final boolean defaultValue;
   private boolean value;

   public BooleanSetting(String id, String name, boolean defaultValue) {
      super(id, name);
      this.defaultValue = defaultValue;
      this.value = defaultValue;
   }

   public boolean get() {
      return this.value;
   }

   public void set(boolean v) {
      if (v != this.value) {
         this.value = v;
         this.fireChanged();
      }
   }

   public void toggle() {
      this.set(!this.value);
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive(this.value);
   }

   @Override
   public void load(JsonElement e) {
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean()) {
         this.value = e.getAsBoolean();
      }
   }

   @Override
   public void reset() {
      this.set(this.defaultValue);
   }

   @Override
   public boolean isDefault() {
      return this.value == this.defaultValue;
   }
}
