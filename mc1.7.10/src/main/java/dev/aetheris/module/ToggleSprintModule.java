package dev.aetheris.module;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;

public final class ToggleSprintModule extends HeldKeyModule {
   public static final String TEXT = "[Sprinting (Toggled)]";
   public static final String TEXT_ALWAYS = "[Sprinting (Always)]";
   public static final String TEXT_SNEAK = "[Sneaking (Hold)]";
   public static final String TEXT_FLY = "[Flying]";
   public final BooleanSetting alwaysSprint = this.always;

   public ToggleSprintModule() {
      super(
         "togglesprint",
         "Toggle Sprint",
         "Press the sprint key once to keep sprinting; press it again to stop.",
         0.075F,
         new BooleanSetting("alwaysSprint", "Always Sprint", false).describe("Sprint whenever you move forward, without pressing the sprint key."),
         new EnumSetting<>("atStart", "When the game starts", HeldKeyModule.Start.LAST).describe("Whether sprinting is toggled on in a new game."),
         new BooleanSetting("showHud", "Toggle Sprint HUD", true),
         "[Sprinting (Toggled)]",
         "[Sprinting (Always)]",
         "[Sneaking (Hold)]",
         "[Flying]"
      );
   }

   public boolean isSprintToggled() {
      return this.isToggled();
   }

   public boolean isSprintHeld() {
      return this.isHeld();
   }

   public void setSprintToggled(boolean on) {
      this.setToggled(on);
   }

   public void toggleSprint() {
      this.flip();
   }
}
