package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.mc189.render.HurtTint;

public final class HitColor extends Module {
   public final ColorSetting color = this.add(new ColorSetting("color", "Color", 1308557312, true))
      .fixed()
      .describe("The opacity sets how strong the flash is. Vanilla's is red at 30%.");

   public HitColor() {
      super("hitcolor", "Hit Color", "Change the color of the flash when a mob or player takes damage.", Category.VISUAL, false);
   }

   public void tick() {
      if (this.isEnabled()) {
         int c = this.color.get();
         HurtTint.set((c >> 16 & 0xFF) / 255.0F, (c >> 8 & 0xFF) / 255.0F, (c & 0xFF) / 255.0F, (c >>> 24) / 255.0F);
      } else {
         HurtTint.reset();
      }
   }
}
