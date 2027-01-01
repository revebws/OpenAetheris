package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.SidebarNumbers;

public final class Scoreboard extends Module {
   public final BooleanSetting hideNumbers = this.add(new BooleanSetting("hideNumbers", "Hide red numbers", true))
      .describe("The score column on the right. Servers like Hypixel use it only to order the lines.");
   public final BooleanSetting keepScores = this.add(new BooleanSetting("keepScores", "Keep real scores", false))
      .describe("Hides the numbers only when they count the lines or are all the same. Kills or points stay.")
      .visibleWhen(this.hideNumbers::get);
   public final BooleanSetting background = this.add(new BooleanSetting("background", "Background", true));
   public final SliderSetting opacity = this.add(new SliderSetting("opacity", "Background opacity", 100.0, 10.0, 200.0, 10.0).suffix("%"))
      .describe("100% is vanilla's.")
      .visibleWhen(this.background::get);
   public final BooleanSetting shadow = this.add(new BooleanSetting("shadow", "Text shadow", false));
   public final BooleanSetting hide = this.add(new BooleanSetting("hide", "Hide the scoreboard", false));

   public Scoreboard() {
      super("scoreboard", "Scoreboard", "Hide the red numbers, change the background, or hide the sidebar.", Category.VISUAL, false);
   }

   public boolean shown() {
      return !this.isEnabled() || !this.hide.get();
   }

   public boolean keepsScores() {
      return this.isEnabled() && this.hideNumbers.get() && this.keepScores.get();
   }

   public boolean numbers(int[] scores) {
      return !this.isEnabled() || !this.hideNumbers.get() || this.keepsScores() && !SidebarNumbers.onlyOrder(scores);
   }

   public boolean shadow() {
      return this.isEnabled() && this.shadow.get();
   }

   public int background(int color) {
      if (!this.isEnabled()) {
         return color;
      } else if (!this.background.get()) {
         return 0;
      } else {
         int alpha = Math.min(255, Math.round((color >>> 24) * this.opacity.getFloat() / 100.0F));
         return alpha << 24 | color & 16777215;
      }
   }
}
