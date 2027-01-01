package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.hud.HudStyle;
import net.minecraft.client.Minecraft;

abstract class WorldHud extends HudModule {
   private final BooleanSetting background = this.add(new BooleanSetting("background", "Background", true));
   private final ColorSetting backgroundColor = this.add(new ColorSetting("backgroundColor", "Background color", Integer.MIN_VALUE, true))
      .visibleWhen(this.background::get);
   private final BooleanSetting border = this.add(new BooleanSetting("border", "Border", false)).visibleWhen(this.background::get);
   private final ColorSetting borderColor = this.add(new ColorSetting("borderColor", "Border color", -1711276033, true))
      .visibleWhen(() -> this.background.get() && this.border.get());
   private final SliderSetting radius = this.add(new SliderSetting("radius", "Corner radius", 2.0, 0.0, 6.0, 1.0).suffix(" px"))
      .visibleWhen(this.background::get);
   private final SliderSetting paddingSetting = this.add(new SliderSetting("padding", "Padding", 3.0, 0.0, 8.0, 1.0).suffix(" px"))
      .visibleWhen(this.background::get);
   private final BooleanSetting shadow = this.add(new BooleanSetting("shadow", "Text shadow", true));
   protected final ColorSetting textColor = this.add(new ColorSetting("textColor", "Text color", -1, false));
   protected final ColorSetting accentColor;
   private boolean available;
   protected float padding;

   WorldHud(String id, String name, String description, Anchor anchor, float y, int accent) {
      super(id, name, description, false, anchor, (0.5F - anchor.fx()) * 0.02F, y - anchor.fy());
      this.accentColor = this.add(new ColorSetting("accentColor", "Accent color", accent, false));
   }

   void tick(Minecraft mc) {
      if (this.isEnabled()) {
         this.sample(mc);
      }
   }

   protected abstract void sample(Minecraft var1);

   protected final void setAvailable(boolean value) {
      this.available = value;
   }

   protected final boolean hasData() {
      return this.available;
   }

   protected final boolean shouldDraw() {
      return this.available || isEditorPreview();
   }

   @Override
   protected void onDisable() {
      this.available = false;
   }

   protected final void size(float contentWidth, float contentHeight) {
      this.padding = this.background.get() ? this.paddingSetting.getFloat() : 0.0F;
      this.getElement().setSize(contentWidth + this.padding * 2.0F, contentHeight + this.padding * 2.0F);
   }

   protected final void drawBackground(HudCanvas canvas) {
      if (this.background.get()) {
         HudStyle.panel(
            canvas,
            this.getElement().getWidth(),
            this.getElement().getHeight(),
            this.backgroundColor.get(),
            this.border.get() ? this.borderColor.get() : 0,
            this.radius.getFloat()
         );
      }
   }

   protected final void drawText(HudCanvas canvas, String text, float x, float y, int color) {
      canvas.drawText(text, x + this.padding, y + this.padding, color, this.shadow.get());
   }

   protected static String decimal(long units, int precision) {
      if (precision == 0) {
         return Long.toString(units);
      } else {
         long magnitude = Math.abs(units);
         int divisor = precision == 1 ? 10 : (precision == 2 ? 100 : 1000);
         long fraction = magnitude % divisor;
         String sign = units < 0L ? "-" : "";
         String zeroes = precision == 3 && fraction < 10L ? "00" : (precision >= 2 && fraction < divisor / 10 ? "0" : "");
         return sign + magnitude / divisor + "." + zeroes + fraction;
      }
   }
}
