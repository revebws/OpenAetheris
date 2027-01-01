package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.hud.HudStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_49122968;
import net.minecraft.unmapped.C_57778754;

abstract class PvpHud extends HudModule {
   static final int PAD = 4;
   static final int GAP = 6;
   static final int DIM = -4931887;
   static final int TRACK = 1448765825;
   static final int WARNING = -35185;
   final BooleanSetting background = this.add(new BooleanSetting("background", "Background", true));
   final ColorSetting backgroundColor = this.add(new ColorSetting("backgroundColor", "Background color", Integer.MIN_VALUE, true))
      .visibleWhen(this.background::get);
   final BooleanSetting border = this.add(new BooleanSetting("border", "Border", false)).visibleWhen(this.background::get);
   final ColorSetting borderColor = this.add(new ColorSetting("borderColor", "Border color", -1711276033, true))
      .visibleWhen(() -> this.background.get() && this.border.get());
   final SliderSetting radius = this.add(new SliderSetting("radius", "Corner radius", 2.0, 0.0, 6.0, 1.0).suffix(" px")).visibleWhen(this.background::get);
   final ColorSetting textColor = this.add(new ColorSetting("textColor", "Text color", -1, false));
   final BooleanSetting shadow = this.add(new BooleanSetting("shadow", "Text shadow", true));
   boolean ready;

   PvpHud(String id, String name, String description, Anchor anchor, float x, float y) {
      super(id, name, description, false, anchor, x, y);
   }

   abstract void sample(Minecraft var1, C_57778754 var2);

   abstract void drawContent(HudCanvas var1);

   boolean hasContent() {
      return true;
   }

   void clearSession() {
      this.ready = false;
   }

   @Override
   protected final void onDisable() {
      this.clearSession();
   }

   @Override
   public final void draw(HudCanvas canvas) {
      if (isEditorPreview() || this.ready && this.hasContent()) {
         if (this.background.get() && this.drawBackground()) {
            this.drawBox(canvas, 0.0F, 0.0F, this.getElement().getWidth(), this.getElement().getHeight(), this.backgroundColor.get());
         }

         this.drawContent(canvas);
      }
   }

   boolean drawBackground() {
      return true;
   }

   void drawBox(HudCanvas canvas, float x, float y, float width, float height, int fill) {
      HudStyle.panel(canvas, x, y, width, height, fill, this.background.get() && this.border.get() ? this.borderColor.get() : 0, this.radius.getFloat());
   }

   void text(HudCanvas canvas, String text, float x, float y, int color) {
      canvas.drawText(text, x, y, color, this.shadow.get());
   }

   void centered(HudCanvas canvas, String text, float x, float y, int color) {
      this.text(canvas, text, x - canvas.textWidth(text) * 0.5F, y, color);
   }

   static void meter(HudCanvas canvas, float x, float y, float width, float fraction, int color) {
      canvas.fillRect(x, y, x + width, y + 2.0F, 1448765825);
      if (fraction > 0.0F) {
         canvas.fillRect(x, y, x + width * Math.min(fraction, 1.0F), y + 2.0F, color);
      }
   }

   static String plain(String name) {
      return name.indexOf(167) == -1 ? name : C_49122968.m_43649046(name);
   }

   static String oneDecimal(float value) {
      int tenths = Math.round(value * 10.0F);
      return tenths % 10 == 0 ? Integer.toString(tenths / 10) : tenths / 10 + "." + tenths % 10;
   }

   static String percent(float value) {
      return Math.round(value * 100.0F) + "%";
   }
}
