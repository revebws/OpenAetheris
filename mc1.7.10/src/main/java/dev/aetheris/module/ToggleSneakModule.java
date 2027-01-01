package dev.aetheris.module;

import dev.aetheris.core.setting.BooleanSetting;

public final class ToggleSneakModule extends HeldKeyModule {
   public static final String TEXT = "[Sneaking (Toggled)]";

   public ToggleSneakModule() {
      super(
         "togglesneak",
         "Toggle Sneak",
         "Press the sneak key once to keep sneaking; press it again to stop.",
         0.115F,
         null,
         null,
         new BooleanSetting("showHud", "Toggle Sneak HUD", true),
         "[Sneaking (Toggled)]",
         null,
         null,
         null
      );
   }
}
