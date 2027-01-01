package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.hud.Overlay;

public final class Titles extends Module {
   public final SliderSetting scale = this.add(new SliderSetting("scale", "Size", 50.0, 20.0, 100.0, 5.0).suffix("%")).describe("100% is vanilla's size.");
   public final BooleanSetting fit = this.add(new BooleanSetting("fit", "Fit to the screen", false))
      .describe("A title that is wider than the screen gets as small as it has to be to show all of it.");
   public final BooleanSetting title = this.add(new BooleanSetting("title", "Show title", true));
   public final BooleanSetting subtitle = this.add(new BooleanSetting("subtitle", "Show subtitle", true));
   public final SliderSetting x = this.add(new SliderSetting("x", "Left and right", 0.0, -45.0, 45.0, 1.0).suffix("%"))
      .describe("Moves the titles sideways, in percent of the screen's width.");
   public final SliderSetting y = this.add(new SliderSetting("y", "Up and down", 0.0, -45.0, 45.0, 1.0).suffix("%"))
      .describe("Moves the titles down (or up), in percent of the screen's height.");

   public Titles() {
      super("title", "Title", "Make server titles smaller, move them or hide them.", Category.VISUAL, false);
   }

   public float scale(float vanilla) {
      return this.isEnabled() ? vanilla * this.scale.getFloat() / 100.0F : vanilla;
   }

   public float scale(float vanilla, int textWidth, int screenWidth) {
      float scale = this.scale(vanilla);
      if (this.isEnabled() && this.fit.get() && textWidth > 0) {
         float aside = Overlay.TITLE.isMoved() ? 0.0F : Math.abs(this.x.getFloat()) / 100.0F;
         return Math.min(scale, room(screenWidth, aside) / textWidth);
      } else {
         return scale;
      }
   }

   static float room(int screenWidth, float aside) {
      return Math.max(screenWidth / 3.0F, screenWidth * (1.0F - 2.0F * aside) - 8.0F);
   }

   public float x(float vanilla, int screenWidth) {
      return this.isEnabled() ? vanilla + screenWidth * this.x.getFloat() / 100.0F : vanilla;
   }

   public float y(float vanilla, int screenHeight) {
      return this.isEnabled() ? vanilla + screenHeight * this.y.getFloat() / 100.0F : vanilla;
   }

   public boolean title() {
      return !this.isEnabled() || this.title.get();
   }

   public boolean subtitle() {
      return !this.isEnabled() || this.subtitle.get();
   }
}
