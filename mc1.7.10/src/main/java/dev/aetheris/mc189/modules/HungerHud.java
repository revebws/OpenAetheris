package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.features.HungerBar;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_21828899;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88708284;

final class HungerHud extends StatHud {
   private final BooleanSetting showMax = this.add(new BooleanSetting("max", "Show maximum", true)).visibleWhen(this::numbers);
   private final BooleanSetting saturation = this.add(new BooleanSetting("saturation", "Show saturation", true));
   private final BooleanSetting reserveBar = this.add(new BooleanSetting("reserveBar", "Saturation bar", true))
      .visibleWhen(() -> this.numbers() && this.showsBar() && this.saturation.get());
   private final ColorSetting satColor = this.add(new ColorSetting("satColor", "Saturation color", -9362, false)).visibleWhen(this.saturation::get);
   private final SliderSetting precision = this.add(new SliderSetting("precision", "Saturation decimals", 1.0, 0.0, 2.0, 1.0))
      .visibleWhen(() -> this.numbers() && this.saturation.get());
   private final BooleanSetting preview = this.add(new BooleanSetting("preview", "Preview gains from held food", true)).visibleWhen(this::numbers);
   private final BooleanSetting effects = this.add(new BooleanSetting("effects", "Hunger effect colors", true)).visibleWhen(this::showsGraphic);
   private final BooleanSetting sprintWarning = this.add(new BooleanSetting("sprintWarning", "Warn when food blocks sprinting", true))
      .visibleWhen(() -> this.numbers() || this.customBar());
   private final ColorSetting warningColor = this.add(new ColorSetting("warningColor", "Warning color", -35185, false))
      .visibleWhen(() -> this.sprintWarning.isVisible() && this.sprintWarning.get());
   private final BooleanSetting hideCreative = this.add(new BooleanSetting("hideCreative", "Hide in creative and spectator", true));
   private int foodLevel;
   private float sat;
   private int foodGain;
   private float satGain;
   private boolean creative;
   private boolean blocked;
   private boolean hungry;
   private int points;
   private boolean warn;

   HungerHud() {
      super("hunger_hud", "Hunger", "Track food, saturation and how much your held food restores.", Anchor.BOTTOM_LEFT, 0.01F, -0.182F, -673943, true);
      this.label = "Food";
      this.watchSettings();
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.creative = player.f_77844715.f_63336874 || player.isSpectator();
      C_21828899 food = player.m_78327552();
      int level = food.m_29515665();
      float extra = food.m_46919241();
      boolean low = level <= 6 && !player.f_77844715.f_77637162 && !this.creative;
      boolean effect = player.m_27258118(C_26934808.f_62712340);
      int gain = 0;
      float bonus = 0.0F;
      C_88708284 held = this.numbers() && this.preview.get() ? HungerBar.edible(player) : null;
      if (held != null) {
         gain = Math.max(0, Math.min(20 - level, HungerBar.nutrition(held)));
         bonus = Math.max(0.0F, Math.min(level + gain - extra, HungerBar.saturation(held)));
      }

      if (level != this.foodLevel || extra != this.sat || low != this.blocked || effect != this.hungry || gain != this.foodGain || bonus != this.satGain) {
         this.foodLevel = level;
         this.sat = extra;
         this.blocked = low;
         this.hungry = effect;
         this.foodGain = gain;
         this.satGain = bonus;
         this.dirty = true;
      }
   }

   @Override
   boolean hasContent() {
      return !this.hideCreative.get() || !this.creative;
   }

   @Override
   void present(boolean live) {
      this.points = live ? this.foodLevel : 16;
      float extra = live ? this.sat : 3.5F;
      this.progress = this.points / 20.0F;
      this.iconU = live && this.hungry && this.effects.get() ? 88 : 52;
      this.iconV = 27;
      this.warn = live && this.blocked && this.sprintWarning.get();
      this.value = Integer.toString(this.points);
      if (this.showMax.get()) {
         this.value = this.value + "/20";
      }

      if (this.preview.get() && live && this.foodGain > 0) {
         this.value = this.value + " +" + this.foodGain;
      }

      this.detail = "";
      if (this.saturation.get()) {
         int places = this.precision.getInt();
         this.detail = "Sat " + number(extra, places);
         if (this.preview.get() && live && this.satGain > 0.0F) {
            this.detail = this.detail + " +" + number(this.satGain, places);
         }

         if (this.showsBar() && (!this.numbers() || this.reserveBar.get())) {
            this.reserve = extra / 20.0F;
         }
      }
   }

   @Override
   void tint() {
      if (this.iconU == 88) {
         this.meterColor = -5719454;
      }

      if (this.warn) {
         this.meterColor = this.valueColor = this.warningColor.get();
      }

      this.detailColor = this.satColor.get();
   }

   @Override
   int classicHeight() {
      return 9;
   }

   @Override
   boolean classicFillsRightToLeft() {
      return true;
   }

   @Override
   void drawClassic(HudCanvas c, float x, float y, int width) {
      for (int i = 0; i < 10; i++) {
         pointIcon(c, x + (9 - i) * (width - 9) / 9, y, this.iconU, this.iconV, this.points - 2 * i);
      }
   }
}
