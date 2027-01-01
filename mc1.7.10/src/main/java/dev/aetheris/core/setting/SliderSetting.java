package dev.aetheris.core.setting;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import java.util.function.DoubleFunction;

public final class SliderSetting extends Setting<SliderSetting> {
   private final double min;
   private final double max;
   private final double step;
   private final double defaultValue;
   private double value;
   private String suffix = "";
   private DoubleFunction<String> valueText;
   private boolean logarithmic;
   private double[] snaps;
   private static final double SNAP = 0.025;
   private boolean between;

   public SliderSetting(String id, String name, double defaultValue, double min, double max, double step) {
      super(id, name);
      this.min = min;
      this.max = max;
      this.step = step;
      this.defaultValue = this.sanitize(defaultValue);
      this.value = this.defaultValue;
   }

   public SliderSetting logarithmic() {
      this.logarithmic = this.min > 0.0;
      return this;
   }

   public SliderSetting snaps(double... values) {
      this.snaps = (double[])values.clone();
      return this;
   }

   public SliderSetting loadsBetweenSteps() {
      this.between = true;
      return this;
   }

   public SliderSetting suffix(String s) {
      this.suffix = s;
      return this;
   }

   public String getSuffix() {
      return this.suffix;
   }

   public SliderSetting valueText(DoubleFunction<String> text) {
      this.valueText = text;
      return this;
   }

   public String customText() {
      return this.valueText == null ? null : this.valueText.apply(this.value);
   }

   public double getMin() {
      return this.min;
   }

   public double getMax() {
      return this.max;
   }

   public double getStep() {
      return this.step;
   }

   public double get() {
      return this.value;
   }

   public float getFloat() {
      return (float)this.value;
   }

   public int getInt() {
      return (int)Math.round(this.value);
   }

   public void set(double v) {
      this.take(this.sanitize(v));
   }

   public void setExact(double v) {
      this.take(this.inRange(v));
   }

   public double nearest(double v) {
      return this.sanitize(v);
   }

   private void take(double s) {
      if (s != this.value) {
         this.value = s;
         this.fireChanged();
      }
   }

   public double getFraction() {
      if (!(this.max > this.min)) {
         return 0.0;
      } else {
         return this.logarithmic ? Math.log(this.value / this.min) / Math.log(this.max / this.min) : (this.value - this.min) / (this.max - this.min);
      }
   }

   public void setFraction(double f) {
      double c = Math.max(0.0, Math.min(1.0, f));
      double v = this.logarithmic ? this.min * Math.pow(this.max / this.min, c) : this.min + c * (this.max - this.min);
      if (this.snaps != null) {
         for (double s : this.snaps) {
            if (Math.abs(v - s) <= Math.abs(s) * 0.025) {
               v = s;
               break;
            }
         }
      }

      this.set(v);
   }

   private double inRange(double v) {
      return Double.isNaN(v) ? this.defaultValue : Math.max(this.min, Math.min(this.max, v));
   }

   private double sanitize(double v) {
      double c = this.inRange(v);
      if (this.step > 0.0) {
         c = this.min + Math.round((c - this.min) / this.step) * this.step;
         c = Math.max(this.min, Math.min(this.max, c));
         c = Math.round(c * 1000000.0) / 1000000.0;
      }

      return c;
   }

   @Override
   public JsonElement toJson() {
      return new JsonPrimitive(this.value);
   }

   @Override
   public void load(JsonElement e) {
      if (e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber()) {
         this.value = this.between ? this.inRange(e.getAsDouble()) : this.sanitize(e.getAsDouble());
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
