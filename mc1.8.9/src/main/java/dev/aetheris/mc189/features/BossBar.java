package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.fixes.BossBarTime;
import dev.aetheris.mc189.hud.HudIcons;
import net.minecraft.unmapped.C_93010634;

public final class BossBar extends HudModule {
   private static final int BAR_W = 182;
   private static final int BAR_H = 5;
   public final BooleanSetting name = this.add(new BooleanSetting("name", "Show name", true));
   public final BooleanSetting bar = this.add(new BooleanSetting("bar", "Show bar", true));
   public final ColorSetting nameColor = this.add(new ColorSetting("nameColor", "Name color", -1, false)).visibleWhen(this.name::get);
   public final BooleanSetting shadow = this.add(new BooleanSetting("shadow", "Text shadow", true)).visibleWhen(this.name::get);

   public BossBar() {
      super("bossbar", "Boss Bar", "Move, resize or hide the boss health bar.", Category.HUD, false, Anchor.TOP_CENTER, 0.0F, 0.02F);
   }

   public boolean replacesVanilla() {
      if (!this.isEnabled()) {
         return false;
      } else {
         if (C_93010634.f_04281774 != null && C_93010634.f_91711528 > 0) {
            C_93010634.f_91711528 = C_93010634.f_91711528 - BossBarTime.passed();
         }

         return true;
      }
   }

   private static boolean active() {
      return C_93010634.f_04281774 != null && C_93010634.f_91711528 > 0;
   }

   @Override
   public void update(HudCanvas canvas) {
      int h = 0;
      if (this.name.get()) {
         h += canvas.fontHeight();
      }

      if (this.bar.get()) {
         h += this.name.get() ? 6 : 5;
      }

      this.getElement().setSize(182.0F, Math.max(h, 1));
   }

   @Override
   public void draw(HudCanvas canvas) {
      boolean preview = isEditorPreview();
      if (preview || active()) {
         String title = preview && !active() ? "Wither" : C_93010634.f_04281774;
         float health = preview && !active() ? 0.75F : Math.max(0.0F, Math.min(1.0F, C_93010634.f_54671275));
         float y = 0.0F;
         if (this.name.get()) {
            float x = (182 - canvas.textWidth(title)) / 2.0F;
            canvas.drawText(title, x, 0.0F, this.nameColor.get(), this.shadow.get());
            y = canvas.fontHeight() + 1;
         }

         if (this.bar.get()) {
            HudIcons.sprite(canvas, 0, 74, 182, 5, 0.0F, y, 182.0F, 5.0F);
            int filled = (int)(health * 183.0F);
            if (filled > 0) {
               int w = Math.min(182, filled);
               HudIcons.sprite(canvas, 0, 79, w, 5, 0.0F, y, w, 5.0F);
            }
         }
      }
   }
}
