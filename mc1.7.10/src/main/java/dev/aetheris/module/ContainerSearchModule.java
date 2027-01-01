package dev.aetheris.module;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;

public class ContainerSearchModule extends Module {
   public static final int WIDTH = 90;
   public static final int HEIGHT = 14;
   private static final int GAP = 3;
   public static final String HINT = "Search";
   public static final int MAX_LENGTH = 64;
   public static final int TEXT = -2039584;
   public static final int NOTHING = -38037;
   public final BooleanSetting focus = this.add(new BooleanSetting("focus", "Ready to type", false))
      .describe("Letters go into the field as soon as the container opens. Escape still closes it.");
   public final BooleanSetting frame = this.add(new BooleanSetting("frame", "Frame matches", true));
   public final ColorSetting frameColor = this.add(new ColorSetting("frameColor", "Frame color", -9183041, true)).visibleWhen(this.frame::get);
   public final BooleanSetting shade = this.add(new BooleanSetting("shade", "Shade the others", true));
   public final ColorSetting shadeColor = this.add(new ColorSetting("shadeColor", "Shade color", -1340598248, true)).visibleWhen(this.shade::get);

   public ContainerSearchModule(String containers) {
      super(
         "containersearch",
         "Container Search",
         "Search " + containers + " and your inventory by name, enchantment, effect or lore. Click the field or press Ctrl+F.",
         Category.GAMEPLAY,
         false
      );
   }

   public static boolean above(int top) {
      return top >= 17;
   }

   public static int fieldX(int containerWidth, int top) {
      return containerWidth - 90 - (above(top) ? 0 : 6);
   }

   public static int fieldY(int top) {
      return above(top) ? -17 : 3;
   }
}
