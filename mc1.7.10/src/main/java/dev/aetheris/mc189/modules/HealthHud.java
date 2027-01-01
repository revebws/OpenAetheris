package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_26934808;
import net.minecraft.unmapped.C_57778754;

final class HealthHud extends StatHud {
   private final EnumSetting<HealthHud.Units> units = this.add(new EnumSetting<>("units", "Units", HealthHud.Units.HEARTS)).visibleWhen(this::numbers);
   private final SliderSetting precision = this.add(new SliderSetting("precision", "Decimal places", 1.0, 0.0, 2.0, 1.0)).visibleWhen(this::numbers);
   private final BooleanSetting showMax = this.add(new BooleanSetting("max", "Show maximum", true))
      .visibleWhen(() -> this.numbers() && this.units.get() != HealthHud.Units.PERCENT);
   private final BooleanSetting absorption = this.add(new BooleanSetting("absorption", "Show absorption", true));
   private final ColorSetting gold = this.add(new ColorSetting("gold", "Absorption color", -11413, false))
      .visibleWhen(() -> this.absorption.get() && (this.numbers() || this.customBar()));
   private final BooleanSetting effects = this.add(new BooleanSetting("effects", "Poison and wither colors", true)).visibleWhen(this::showsGraphic);
   private final SliderSetting warning = this.add(new SliderSetting("warning", "Warn below", 30.0, 0.0, 100.0, 5.0).suffix("%"))
      .visibleWhen(() -> this.numbers() || this.customBar());
   private final ColorSetting warningColor = this.add(new ColorSetting("warningColor", "Warning color", -35185, false))
      .visibleWhen(() -> this.warning.isVisible() && this.warning.getInt() > 0);
   private final BooleanSetting hideCreative = this.add(new BooleanSetting("hideCreative", "Hide in creative and spectator", false));
   private float health;
   private float max;
   private float absorbed;
   private boolean creative;
   private boolean hardcore;
   private int heart;
   private int slots;
   private int extraSlots;
   private float filledPoints;
   private float bonusPoints;

   HealthHud() {
      super("health_hud", "Health", "Track health, absorption and low health warnings.", Anchor.BOTTOM_LEFT, 0.01F, -0.08F, -1150587, true);
      this.watchSettings();
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.creative = player.f_77844715.f_63336874 || player.isSpectator();
      float current = player.m_09697920();
      float maximum = player.m_42484344();
      float extra = player.m_25185826();
      int type = player.m_27258118(C_26934808.f_28356883) ? 88 : (player.m_27258118(C_26934808.f_30018412) ? 124 : 52);
      boolean hard = mc.f_26407825.m_67440400().m_54777902();
      if (this.health != current || this.max != maximum || this.absorbed != extra || this.heart != type || this.hardcore != hard) {
         this.health = current;
         this.max = maximum;
         this.absorbed = extra;
         this.heart = type;
         this.hardcore = hard;
         this.dirty = true;
      }
   }

   @Override
   boolean hasContent() {
      return !this.hideCreative.get() || !this.creative;
   }

   @Override
   void present(boolean live) {
      float limit = live ? this.max : 20.0F;
      float current = live ? this.health : 15.0F;
      float extra = this.absorption.get() ? (live ? this.absorbed : 4.0F) : 0.0F;
      this.progress = limit > 0.0F ? Math.clamp(current / limit, 0.0F, 1.0F) : 0.0F;
      this.iconU = live && this.effects.get() ? this.heart : 52;
      this.iconV = live && this.hardcore ? 45 : 0;
      int places = this.precision.getInt();
      if (this.units.get() == HealthHud.Units.PERCENT) {
         this.value = number(this.progress * 100.0F, places) + "%";
         this.detail = extra > 0.0F && limit > 0.0F ? "+" + number(extra / limit * 100.0F, places) + "%" : "";
      } else {
         int divisor = this.units.get() == HealthHud.Units.HEARTS ? 2 : 1;
         this.value = number(current / divisor, places);
         if (this.showMax.get()) {
            this.value = this.value + "/" + number(limit / divisor, places);
         }

         this.detail = extra > 0.0F ? "+" + number(extra / divisor, places) : "";
      }

      this.slots = Math.max(1, (int)Math.ceil(limit / 2.0F));
      this.filledPoints = current;
      this.extraSlots = (int)Math.ceil(extra / 2.0F);
      this.bonusPoints = extra;
      if (extra > 0.0F && limit > 0.0F && this.showsBar() && (!this.classic() || !this.classicFits())) {
         this.reserve = extra / limit;
      }
   }

   @Override
   void tint() {
      if (this.iconU == 88) {
         this.meterColor = -4932537;
      }

      if (this.iconU == 124) {
         this.meterColor = -5859158;
      }

      if (this.progress * 100.0F < this.warning.getInt()) {
         this.meterColor = this.valueColor = this.warningColor.get();
      }

      this.detailColor = this.gold.get();
   }

   @Override
   boolean classicFits() {
      return this.slots <= 40 && this.extraSlots <= 10;
   }

   @Override
   int classicHeight() {
      return (this.slots + this.extraSlots + 9) / 10 * 10 - 1;
   }

   @Override
   void drawClassic(HudCanvas c, float x, float y, int width) {
      for (int i = 0; i < this.slots + this.extraSlots; i++) {
         boolean goldHeart = i >= this.slots;
         float points = goldHeart ? this.bonusPoints - (i - this.slots) * 2 : this.filledPoints - i * 2;
         pointIcon(c, x + i % 10 * (width - 9) / 9, y + i / 10 * 10, goldHeart ? 160 : this.iconU, this.iconV, points);
      }
   }

   private static enum Units {
      HEARTS,
      POINTS,
      PERCENT;

      @Override
      public String toString() {
         return switch (this) {
            case HEARTS -> "Hearts";
            case POINTS -> "Health points";
            case PERCENT -> "Percent";
         };
      }
   }
}
