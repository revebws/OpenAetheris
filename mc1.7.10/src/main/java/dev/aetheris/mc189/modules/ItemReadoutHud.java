package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.hud.HudIcons;
import net.minecraft.unmapped.C_88708284;

abstract class ItemReadoutHud extends PvpHud {
   private static final int SIZE = 16;
   final EnumSetting<ItemReadoutHud.Icon> icon = this.add(new EnumSetting<>("icon", "Item icon", ItemReadoutHud.Icon.LEFT));
   C_88708284 item;
   boolean glint;
   String label;
   String value;
   int valueColor;
   int labelColor;
   float progress;
   int meterColor;
   Equipment enchantments;
   boolean fullNames;
   int enchantColor;
   String reserve;
   private int valueWidth;
   private int textWidth;
   private int textHeight;
   private int firstLine;
   private boolean drawIcon;

   ItemReadoutHud(String id, String name, String description, Anchor anchor, float x, float y) {
      super(id, name, description, anchor, x, y);
   }

   abstract void present(boolean var1);

   @Override
   void clearSession() {
      super.clearSession();
      this.item = null;
      this.enchantments = null;
   }

   @Override
   public final void update(HudCanvas canvas) {
      boolean preview = !this.ready || !this.hasContent();
      if (!preview || isEditorPreview()) {
         this.label = "";
         this.value = "";
         this.labelColor = this.valueColor = this.textColor.get();
         this.progress = Float.NaN;
         this.reserve = "";
         this.enchantments = null;
         this.item = null;
         this.present(preview);
         this.drawIcon = this.item != null && this.icon.get() != ItemReadoutHud.Icon.OFF;
         int labelWidth = canvas.textWidth(this.label);
         this.valueWidth = canvas.textWidth(this.value);
         this.textWidth = labelWidth + (labelWidth > 0 && this.valueWidth > 0 ? 6 : 0) + Math.max(this.valueWidth, canvas.textWidth(this.reserve));
         this.firstLine = this.textWidth == 0 ? 0 : canvas.fontHeight();
         this.textHeight = this.firstLine;
         if (this.enchantments != null) {
            for (int i = 0; i < this.enchantments.lines(); i++) {
               this.textWidth = Math.max(this.textWidth, canvas.textWidth(this.enchantments.line(i, this.fullNames)));
               this.textHeight = this.textHeight + canvas.fontHeight() + (this.textHeight > 0 ? 1 : 0);
            }
         }

         if (!Float.isNaN(this.progress)) {
            this.textWidth = Math.max(this.textWidth, 36);
            this.textHeight += 4;
         }

         int width = this.textWidth + (this.drawIcon ? 16 + (this.textWidth > 0 ? 4 : 0) : 0);
         this.getElement().setSize(width + 8, Math.max(this.textHeight, this.drawIcon ? 16 : 0) + 8);
      }
   }

   @Override
   final void drawContent(HudCanvas canvas) {
      float center = this.getElement().getHeight() / 2.0F;
      boolean right = this.drawIcon && this.icon.get() == ItemReadoutHud.Icon.RIGHT;
      if (this.drawIcon) {
         float x = right ? this.getElement().getWidth() - 4.0F - 16.0F : 4.0F;
         HudIcons.item(canvas, this.item, x, center - 8.0F, 16.0F, this.glint);
      }

      float x = 4 + (this.drawIcon && !right ? 20 : 0);
      float y = (int)(center - this.textHeight / 2.0F);
      if (!this.label.isEmpty()) {
         this.text(canvas, this.label, x, y, this.labelColor);
      }

      if (!this.value.isEmpty()) {
         this.text(canvas, this.value, x + this.textWidth - this.valueWidth, y, this.valueColor);
      }

      y += this.firstLine;
      if (this.enchantments != null) {
         for (int i = 0; i < this.enchantments.lines(); i++) {
            y += this.firstLine <= 0 && i <= 0 ? 0.0F : 1.0F;
            String line = this.enchantments.line(i, this.fullNames);
            this.text(canvas, line, right ? x + this.textWidth - canvas.textWidth(line) : x, y, this.enchantColor);
            y += canvas.fontHeight();
         }
      }

      if (!Float.isNaN(this.progress)) {
         meter(canvas, x, y + 2.0F, this.textWidth, this.progress, this.meterColor);
      }
   }

   static enum Icon {
      LEFT("Left"),
      RIGHT("Right"),
      OFF("Off");

      private final String label;

      private Icon(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
