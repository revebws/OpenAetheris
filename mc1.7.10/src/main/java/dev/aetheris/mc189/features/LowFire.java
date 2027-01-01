package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.video.TextureAnimations;

public final class LowFire extends Module {
   public final SliderSetting lower = this.add(new SliderSetting("lower", "Lower by", 30.0, 0.0, 35.0, 5.0).suffix("%"))
      .describe("How far the flames move down, in parts of their height. At most 10% while the Fire texture animation is off.");
   public final SliderSetting opacity = this.add(new SliderSetting("opacity", "Opacity", 100.0, 10.0, 100.0, 5.0).suffix("%")).describe("100% is vanilla's.");
   private static final float STILL = 0.1F;

   public LowFire() {
      super("lowfire", "Low Fire", "Moves the fire overlay down so it covers less of the screen while you burn.", Category.VISUAL, false);
   }

   public float flameY(float vanilla) {
      if (!this.isEnabled()) {
         return vanilla;
      } else {
         float down = this.lower.getFloat() / 100.0F;
         return vanilla - (TextureAnimations.fireMoves() ? down : Math.min(down, 0.1F));
      }
   }

   public float flameAlpha(float vanilla) {
      return this.isEnabled() ? vanilla * this.opacity.getFloat() / 100.0F : vanilla;
   }
}
