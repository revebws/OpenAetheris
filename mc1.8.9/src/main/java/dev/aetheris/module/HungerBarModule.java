package dev.aetheris.module;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import java.util.Locale;

public abstract class HungerBarModule extends Module {
   public static final int FULL = 20;
   public static final int ICON = 9;
   public static final int STEP = 8;
   public static final int WIDTH = 81;
   public final BooleanSetting saturation = this.add(new BooleanSetting("saturation", "Show saturation", true))
      .describe("A line under the hunger bar. While there is saturation left, you do not get hungrier.");
   public final ColorSetting color = this.add(new ColorSetting("color", "Saturation color", -14003, false)).visibleWhen(this.saturation::get);
   public final BooleanSetting preview = this.add(new BooleanSetting("preview", "Preview held food", true))
      .describe("Shows faintly what the food in your hand would fill up.");
   public final BooleanSetting tooltip = this.add(new BooleanSetting("tooltip", "Values in tooltips", true))
      .describe("Adds the hunger and saturation points of a food to its tooltip.");

   protected HungerBarModule() {
      super("hungerbar", "Hunger Bar", "See your saturation on the game's hunger bar, and what a food gives before you eat it.", Category.VISUAL, false);
   }

   public static float pulse(long nanos) {
      return 0.45F + 0.25F * (float)Math.sin(nanos / 1.0E9 * Math.PI * 4.0 / 3.0);
   }

   public String tooltipLine(int nutrition, float saturation) {
      return this.isEnabled() && this.tooltip.get() ? "Hunger " + nutrition + ", saturation " + number(saturation) : null;
   }

   static String number(float value) {
      String text = String.format(Locale.ROOT, "%.1f", value);
      return text.endsWith(".0") ? text.substring(0, text.length() - 2) : text;
   }

   public record Points(int food, float saturation) {
      public static HungerBarModule.Points of(int food, float saturation) {
         return new HungerBarModule.Points(Math.max(0, Math.min(20, food)), Float.isNaN(saturation) ? 0.0F : Math.max(0.0F, Math.min(20.0F, saturation)));
      }

      public HungerBarModule.Points eat(int nutrition, float more) {
         int full = Math.max(0, Math.min(20, this.food + nutrition));
         return new HungerBarModule.Points(full, Math.max(0.0F, Math.min((float)full, this.saturation + more)));
      }

      public int line() {
         return Math.round(this.saturation * 81.0F / 20.0F);
      }
   }
}
