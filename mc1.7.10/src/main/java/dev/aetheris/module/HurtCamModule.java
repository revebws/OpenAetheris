package dev.aetheris.module;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.SliderSetting;

public final class HurtCamModule extends Module {
   public final SliderSetting intensity = this.add(new SliderSetting("intensity", "Intensity", 0.0, 0.0, 1.0, 0.05))
      .describe("0 keeps the camera still, 1 tilts it as far as vanilla.");

   public HurtCamModule() {
      super("hurtcam", "HurtCam", "Make the camera tilt less when you take damage, or not at all.", Category.VISUAL, false);
   }

   public float scale() {
      return this.isEnabled() ? (float)this.intensity.get() : 1.0F;
   }
}
