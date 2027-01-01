package dev.aetheris.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.HashMap;
import java.util.Map;

public final class EnumSetting<E extends Enum<E>> extends Setting<EnumSetting<E>> {
   private final E[] values;
   private final E defaultValue;
   private final Map<String, E> aliases = new HashMap<>();
   private E value;

   public EnumSetting(String id, String name, E defaultValue) {
      super(id, name);
      this.values = defaultValue.getDeclaringClass().getEnumConstants();
      this.defaultValue = defaultValue;
      this.value = defaultValue;
   }

   public E get() {
      return this.value;
   }

   public E[] getValues() {
      return this.values;
   }

   public void set(E v) {
      if (v != null && v != this.value) {
         this.value = v;
         this.fireChanged();
      }
   }

   public EnumSetting<E> alias(String name, E value) {
      this.aliases.put(name, value);
      return this;
   }

   public void cycle(int direction) {
      int n = this.values.length;
      this.set(this.values[((this.value.ordinal() + direction) % n + n) % n]);
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive(this.value.name());
   }

   @Override
   public void load(JsonElement e) {
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
         String s = e.getAsString();

         for (E v : this.values) {
            if (v.name().equals(s)) {
               this.value = v;
               return;
            }
         }

         E renamed = this.aliases.get(s);
         if (renamed != null) {
            this.value = renamed;
         }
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
