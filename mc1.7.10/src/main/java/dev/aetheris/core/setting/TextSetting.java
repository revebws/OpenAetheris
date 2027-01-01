package dev.aetheris.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class TextSetting extends Setting<TextSetting> {
   private final String defaultValue;
   private final int maxLength;
   private String value;
   private boolean chat;
   private boolean secret;

   public TextSetting(String id, String name, String defaultValue, int maxLength) {
      super(id, name);
      this.defaultValue = defaultValue;
      this.maxLength = maxLength;
      this.value = defaultValue;
   }

   public TextSetting chat() {
      this.chat = true;
      return this;
   }

   public TextSetting secret() {
      this.secret = true;
      return this;
   }

   public boolean isSecret() {
      return this.secret;
   }

   private String allowed(String v) {
      if (this.chat && v.chars().anyMatch(TextSetting::forbidden)) {
         v = v.codePoints().filter(c -> !forbidden(c)).collect(StringBuilder::new, StringBuilder::appendCodePoint, StringBuilder::append).toString();
      }

      return v.length() > this.maxLength ? v.substring(0, this.maxLength) : v;
   }

   private static boolean forbidden(int c) {
      return c == 167 || c < 32 || c == 127;
   }

   public String get() {
      return this.value;
   }

   public String getDefault() {
      return this.defaultValue;
   }

   public int getMaxLength() {
      return this.maxLength;
   }

   public void set(String v) {
      v = v == null ? "" : this.allowed(v);
      if (!v.equals(this.value)) {
         this.value = v;
         this.fireChanged();
      }
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive(this.value);
   }

   @Override
   public void load(JsonElement e) {
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isString()) {
         this.value = this.allowed(e.getAsString());
      }
   }

   @Override
   public void reset() {
      this.set(this.defaultValue);
   }

   @Override
   public boolean isDefault() {
      return this.value.equals(this.defaultValue);
   }
}
