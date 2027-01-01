package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;

abstract class ReadoutHud extends WorldHud {
   private EnumSetting<ReadoutHud.LabelPlace> labelPlace;
   private String prefix = "";
   private String value = "";
   private String suffix = "";
   private float labelX;
   private float valueX;
   private float suffixX;
   private float labelY;
   private float valueY;
   private float contentWidth;
   private boolean icon;
   private float meterFill;
   private int textHeight;
   private ReadoutHud.History chart;

   ReadoutHud(String id, String name, String description, Anchor anchor, float y, int accent) {
      super(id, name, description, anchor, y, accent);
   }

   protected final BooleanSetting addLabel(boolean shown) {
      BooleanSetting label = this.add(new BooleanSetting("label", "Show label", shown));
      this.labelPlace = this.add(new EnumSetting<>("labelPlace", "Label position", ReadoutHud.LabelPlace.LEFT));
      this.labelPlace.visibleWhen(label::get);
      return label;
   }

   protected final void setText(String prefix, String value, String suffix) {
      this.prefix = prefix;
      this.value = value;
      this.suffix = suffix;
   }

   protected final void setIcon(boolean shown) {
      this.icon = shown;
   }

   protected void drawIcon(HudCanvas canvas, float x, float y, float size, int color) {
   }

   protected abstract void refreshText();

   protected float meter() {
      return -1.0F;
   }

   protected ReadoutHud.History history() {
      return null;
   }

   protected int valueColor() {
      return this.textColor.get();
   }

   protected int labelColor() {
      return this.accentColor.get();
   }

   @Override
   public final void update(HudCanvas canvas) {
      if (this.shouldDraw()) {
         this.refreshText();
         ReadoutHud.LabelPlace place = this.labelPlace != null && (!this.prefix.isEmpty() || this.icon) ? this.labelPlace.get() : ReadoutHud.LabelPlace.LEFT;
         boolean ownLine = place == ReadoutHud.LabelPlace.ABOVE || place == ReadoutHud.LabelPlace.BELOW;
         float label = this.icon ? canvas.fontHeight() : (this.prefix.isEmpty() ? 0.0F : canvas.textWidth(this.prefix));
         this.labelX = 0.0F;
         this.valueX = place == ReadoutHud.LabelPlace.LEFT && label > 0.0F ? label + 4.0F : 0.0F;
         this.suffixX = this.valueX + canvas.textWidth(this.value) + (this.suffix.isEmpty() ? 0.0F : 4.0F);
         float line = this.suffix.isEmpty() ? this.suffixX : this.suffixX + canvas.textWidth(this.suffix);
         if (place == ReadoutHud.LabelPlace.RIGHT) {
            this.labelX = line + 4.0F;
            line = this.labelX + label;
         }

         this.meterFill = this.meter();
         this.chart = this.history();
         this.contentWidth = Math.max(this.chart != null ? 64.0F : 0.0F, ownLine ? Math.max(line, label) : line);
         float left = (float)Math.floor((this.contentWidth - line) / 2.0F);
         this.labelX = ownLine ? (float)Math.floor((this.contentWidth - label) / 2.0F) : left + this.labelX;
         this.valueX += left;
         this.suffixX += left;
         int lineHeight = canvas.fontHeight();
         this.labelY = place == ReadoutHud.LabelPlace.BELOW ? lineHeight + 1 : 0.0F;
         this.valueY = place == ReadoutHud.LabelPlace.ABOVE ? lineHeight + 1 : 0.0F;
         this.textHeight = ownLine ? lineHeight * 2 + 1 : lineHeight;
         this.size(this.contentWidth, this.textHeight + (this.chart != null ? 13.0F : (this.meterFill >= 0.0F ? 4.0F : 0.0F)));
      }
   }

   @Override
   public final void draw(HudCanvas canvas) {
      if (this.shouldDraw()) {
         this.drawBackground(canvas);
         int accent = this.labelColor();
         if (this.icon) {
            this.drawIcon(canvas, this.labelX + this.padding, this.labelY + this.padding - 1.0F, canvas.fontHeight(), accent);
         } else if (!this.prefix.isEmpty()) {
            this.drawText(canvas, this.prefix, this.labelX, this.labelY, accent);
         }

         this.drawText(canvas, this.value, this.valueX, this.valueY, this.valueColor());
         if (!this.suffix.isEmpty()) {
            this.drawText(canvas, this.suffix, this.suffixX, this.valueY, accent);
         }

         float y = this.padding + this.textHeight + 2.0F;
         if (this.chart != null) {
            this.chart.draw(canvas, this.padding, y, this.contentWidth, accent);
         } else if (this.meterFill >= 0.0F) {
            canvas.fillRect(this.padding, y, this.padding + this.contentWidth, y + 2.0F, accent & 16777215 | 1073741824);
            if (this.meterFill > 0.0F) {
               canvas.fillRect(this.padding, y, this.padding + this.contentWidth * Math.min(1.0F, this.meterFill), y + 2.0F, accent);
            }
         }
      }
   }

   protected static final class History {
      private static final int COLUMNS = 32;
      private static final int HEIGHT = 11;
      private final float[] values = new float[32];
      private int next;
      private int count;

      void push(float value) {
         this.values[this.next] = Math.max(0.0F, Math.min(1.0F, value));
         this.next = (this.next + 1) % 32;
         this.count = Math.min(32, this.count + 1);
      }

      void clear() {
         this.count = 0;
         this.next = 0;
      }

      private void draw(HudCanvas c, float left, float y, float width, int color) {
         float bottom = y + 11.0F;
         c.fillRect(left, bottom - 1.0F, left + width, bottom, color & 16777215 | 1426063360);

         for (int i = 0; i < this.count; i++) {
            int index = (this.next + 32 - 1 - i) % 32;
            int height = Math.round(this.values[index] * 11.0F);
            if (height > 0) {
               float x1 = left + width - Math.round(i * width / 32.0F);
               float x0 = left + width - Math.round((i + 1) * width / 32.0F);
               c.fillRect(x0, bottom - height, x1, bottom, i == 0 ? color : color & 16777215 | -1073741824);
            }
         }
      }
   }

   static enum LabelPlace {
      LEFT("Left"),
      RIGHT("Right"),
      ABOVE("Above"),
      BELOW("Below");

      private final String label;

      private LabelPlace(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
