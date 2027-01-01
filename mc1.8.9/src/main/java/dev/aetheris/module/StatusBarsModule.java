package dev.aetheris.module;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;

public class StatusBarsModule extends Module {
   public static final int ROW = 10;
   private static final int IN_ROW = 10;
   private static final int MOST = 30;
   public final BooleanSetting hunger = this.add(new BooleanSetting("hunger", "Hunger while riding", true))
      .describe("The hearts of the animal are one row higher.");
   public final BooleanSetting experience = this.add(new BooleanSetting("experience", "Experience while riding", true))
      .describe("The jump bar shows while you charge a jump.");

   public StatusBarsModule() {
      super("statusbars", "Status Bars", "Keep your hunger and experience in view while you ride.", Category.VISUAL, false);
   }

   public boolean keepsHunger() {
      return this.isEnabled() && this.hunger.get();
   }

   public static int textsUp(float maxHealth) {
      int hearts = Math.min(30, (int)(maxHealth + 0.5F) / 2);
      return Math.max(0, (hearts + 10 - 1) / 10 - 1) * 10;
   }

   public boolean keepsExperience(boolean hasExperience, boolean jumping) {
      return this.isEnabled() && this.experience.get() && hasExperience && !jumping;
   }
}
