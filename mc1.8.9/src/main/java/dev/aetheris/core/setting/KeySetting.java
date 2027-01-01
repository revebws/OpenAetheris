package dev.aetheris.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class KeySetting extends Setting<KeySetting> {
   private final int defaultValue;
   private int key;

   public KeySetting(String id, String name, int defaultKey) {
      super(id, name);
      this.defaultValue = defaultKey;
      this.key = defaultKey;
   }

   public int get() {
      return this.key;
   }

   public void set(int k) {
      if (k != this.key) {
         this.key = k;
         this.fireChanged();
      }
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive(this.key);
   }

   @Override
   public void load(JsonElement e) {
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
         this.key = (int)e.getAsDouble();
      }
   }

   @Override
   public void reset() {
      this.set(this.defaultValue);
   }

   @Override
   public boolean isDefault() {
      return this.key == this.defaultValue;
   }
}
