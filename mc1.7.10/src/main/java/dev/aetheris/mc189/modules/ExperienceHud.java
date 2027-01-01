package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.hud.HudIcons;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;

final class ExperienceHud extends StatHud {
   private final EnumSetting<ExperienceHud.Detail> mode = this.add(new EnumSetting<>("detail", "Level details", ExperienceHud.Detail.PERCENT))
      .visibleWhen(this::numbers);
   private final BooleanSetting showLevel = this.add(new BooleanSetting("showLevel", "Show level", true))
      .visibleWhen(() -> this.numbers() && this.mode.get() != ExperienceHud.Detail.LEVEL);
   private final SliderSetting precision = this.add(new SliderSetting("precision", "Percent decimals", 0.0, 0.0, 2.0, 1.0))
      .visibleWhen(() -> this.numbers() && this.mode.get() == ExperienceHud.Detail.PERCENT);
   private final ColorSetting progressColor = this.add(new ColorSetting("progressColor", "Details color", -5707628, false))
      .visibleWhen(() -> this.showLevel.isVisible() && this.showLevel.get());
   private final BooleanSetting hideCreative = this.add(new BooleanSetting("hideCreative", "Hide in creative and spectator", false));
   private int level;
   private int cap;
   private int total;
   private float fraction;
   private boolean creative;

   ExperienceHud() {
      super("experience_hud", "Experience", "Track levels, total XP and points needed to level up.", Anchor.BOTTOM_RIGHT, -0.01F, -0.135F, -7610993, false);
      this.watchSettings();
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.creative = player.f_77844715.f_63336874 || player.isSpectator();
      int needed = player.m_85751587();
      if (this.level != player.f_48390255 || this.fraction != player.f_61630801 || this.cap != needed || this.total != player.f_53417378) {
         this.level = player.f_48390255;
         this.fraction = player.f_61630801;
         this.cap = needed;
         this.total = player.f_53417378;
         this.dirty = true;
      }
   }

   @Override
   boolean hasContent() {
      return !this.hideCreative.get() || !this.creative;
   }

   @Override
   void present(boolean live) {
      int limit = live ? Math.max(1, this.cap) : 23;
      this.progress = live ? Math.clamp(this.fraction, 0.0F, 1.0F) : 0.5217391F;
      int earned = this.progress < 1.0F ? Math.min(limit - 1, Math.round(limit * this.progress)) : limit;
      int places = this.precision.getInt();
      float ceiling = places == 0 ? 99.0F : (places == 1 ? 99.9F : 99.99F);

      this.detail = switch ((ExperienceHud.Detail)this.mode.get()) {
         case LEVEL -> "";
         case PERCENT -> number(this.progress < 1.0F ? Math.min(ceiling, this.progress * 100.0F) : 100.0F, places) + "%";
         case POINTS -> earned + "/" + limit;
         case REMAINING -> limit - earned + " XP left";
         case TOTAL -> (live ? this.total : 124) + " XP";
      };
      if (!this.showLevel.get() && this.mode.get() != ExperienceHud.Detail.LEVEL) {
         this.label = this.mode.get() == ExperienceHud.Detail.TOTAL ? "Total" : "Progress";
         this.value = this.detail;
         this.detail = "";
      } else {
         this.label = "Level";
         this.value = Integer.toString(live ? this.level : 8);
      }
   }

   @Override
   void tint() {
      this.detailColor = this.progressColor.get();
   }

   @Override
   int classicWidth() {
      return 64;
   }

   @Override
   int classicHeight() {
      return 5;
   }

   @Override
   void drawClassic(HudCanvas c, float x, float y, int width) {
      HudIcons.sprite(c, 0, 64, 182, 5, x, y, width, 5.0F);
      int pixels = this.progress < 1.0F ? Math.min(181, Math.round(182.0F * this.progress)) : 182;
      if (pixels > 0) {
         HudIcons.sprite(c, 0, 69, pixels, 5, x, y, width * pixels / 182.0F, 5.0F);
      }
   }

   private static enum Detail {
      LEVEL("Level only"),
      PERCENT("Percent"),
      POINTS("XP progress"),
      REMAINING("XP to next level"),
      TOTAL("Total XP");

      private final String label;

      private Detail(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
