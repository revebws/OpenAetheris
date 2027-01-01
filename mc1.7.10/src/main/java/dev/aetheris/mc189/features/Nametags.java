package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;

public final class Nametags extends Module {
   private static final float VANILLA_BACKGROUND = 0.25F;
   public final BooleanSetting showOwn = this.add(new BooleanSetting("showOwn", "Show own nametag", true)).describe("Your own name tag in third person view.");
   public final BooleanSetting textShadow = this.add(new BooleanSetting("textShadow", "Text shadow", false));
   public final BooleanSetting background = this.add(new BooleanSetting("background", "Background", true));
   public final SliderSetting opacity = this.add(new SliderSetting("backgroundOpacity", "Background opacity", 25.0, 5.0, 100.0, 5.0).suffix("%"));

   public Nametags() {
      super("nametags", "Nametags", "Your own name tag, text shadow and background of name tags.", Category.VISUAL, false);
      this.opacity.visibleWhen(this.background::get);
   }

   public float backgroundAlpha() {
      if (!this.isEnabled()) {
         return 0.25F;
      } else {
         return this.background.get() ? this.opacity.getFloat() / 100.0F : 0.0F;
      }
   }

   public boolean shadow() {
      return this.isEnabled() && this.textShadow.get();
   }

   public boolean showsOwn(C_42232651 entity, C_32232284 rm) {
      if (this.isEnabled() && this.showOwn.get()) {
         Minecraft mc = Minecraft.m_20213497();
         return entity == mc.f_28396371
            && entity == rm.f_95552023
            && mc.f_58088711.f_33865429 != 0
            && Minecraft.m_28306370()
            && rm.isRenderShadow()
            && !entity.m_69151229()
            && entity.f_31600557 == null;
      } else {
         return false;
      }
   }
}
