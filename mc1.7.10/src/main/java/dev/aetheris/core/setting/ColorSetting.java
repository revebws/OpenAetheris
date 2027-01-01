package dev.aetheris.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;

public final class ColorSetting extends Setting<ColorSetting> {
   private static final String RAINBOW = " rainbow ";
   private final boolean hasAlpha;
   private final int defaultValue;
   private int argb;
   private int rainbow;
   private boolean fixed;

   public ColorSetting(String id, String name, int defaultArgb, boolean hasAlpha) {
      super(id, name);
      this.hasAlpha = hasAlpha;
      this.defaultValue = this.normalise(defaultArgb);
      this.argb = this.defaultValue;
   }

   public ColorSetting fixed() {
      this.fixed = true;
      return this;
   }

   public boolean canRainbow() {
      return !this.fixed;
   }

   public boolean hasAlpha() {
      return this.hasAlpha;
   }

   public int get() {
      return this.rainbow == 0 ? this.argb : Rainbow.color(this.argb, this.rainbow);
   }

   public int base() {
      return this.argb;
   }

   public boolean isRainbow() {
      return this.rainbow != 0;
   }

   public int getRainbow() {
      return this.rainbow;
   }

   public void setRainbow(int speed) {
      int s = this.speed(speed);
      if (s != this.rainbow) {
         this.rainbow = s;
         this.fireChanged();
      }
   }

   private int speed(int speed) {
      return !this.fixed && speed > 0 ? Math.min(100, speed) : 0;
   }

   public void set(int v) {
      int n = this.normalise(v);
      if (n != this.argb) {
         this.argb = n;
         this.fireChanged();
      }
   }

   private int normalise(int v) {
      return this.hasAlpha ? v : v | 0xFF000000;
   }

   @Override
   public JsonElement toJson() {
      String color = String.format("#%08X", this.argb);
      return new JsonPrimitive(this.rainbow == 0 ? color : color + " rainbow " + this.rainbow);
   }

   @Override
   public void load(JsonElement e) {
      if (e != null && e.isJsonPrimitive()) {
         try {
            if (e.getAsJsonPrimitive().isString()) {
               String s = e.getAsString();
               int speed = 0;
               int end = s.indexOf(" rainbow ");
               if (end >= 0) {
                  speed = this.speed(Integer.parseInt(s.substring(end + " rainbow ".length()).trim()));
                  s = s.substring(0, end);
               }

               if (s.startsWith("#")) {
                  s = s.substring(1);
               }

               this.argb = this.normalise((int)Long.parseLong(s, 16));
               this.rainbow = speed;
            } else if (e.getAsJsonPrimitive().isNumber()) {
               this.argb = this.normalise(e.getAsInt());
               this.rainbow = 0;
            }
         } catch (NumberFormatException var5) {
         }
      }
   }

   @Override
   public void reset() {
      if (!this.isDefault()) {
         this.argb = this.defaultValue;
         this.rainbow = 0;
         this.fireChanged();
      }
   }

   @Override
   public boolean isDefault() {
      return this.argb == this.defaultValue && this.rainbow == 0;
   }
}
