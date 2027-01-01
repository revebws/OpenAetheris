package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_47465897;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_87542771;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class ArrowsHud extends ItemReadoutHud {
   private final EnumSetting<ArrowsHud.Source> source = this.add(new EnumSetting<>("source", "Count from", ArrowsHud.Source.INVENTORY));
   private final BooleanSetting showLabel = this.add(new BooleanSetting("showLabel", "Show label", false));
   private final BooleanSetting bowOnly = this.add(new BooleanSetting("bowOnly", "Only while holding a bow", false));
   private final BooleanSetting hideEmpty = this.add(new BooleanSetting("hideEmpty", "Hide when empty", false));
   private final BooleanSetting infinity = this.add(new BooleanSetting("infinity", "Indicate unlimited arrows", true))
      .visibleWhen(() -> this.source.get() == ArrowsHud.Source.INVENTORY);
   private final SliderSetting warning = this.add(new SliderSetting("warning", "Warn below", 5.0, 0.0, 64.0, 1.0));
   private final ColorSetting warningColor = this.add(new ColorSetting("warningColor", "Warning color", -35185, false))
      .visibleWhen(() -> this.warning.getInt() > 0);
   private final String[] counts = new String[]{"0", "0", "0"};
   private final int[] totals = new int[3];
   private C_88708284 arrow;
   private boolean holdingBow;
   private boolean unlimited;
   private String unlimitedCount = "∞ 0";

   ArrowsHud() {
      super("arrows", "Arrow Count", "Count arrows in your inventory, hotbar or reserve.", Anchor.BOTTOM_RIGHT, -0.01F, -0.03F);
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      C_88708284 held = player.m_68650840();
      this.holdingBow = held != null && held.m_23235460() == C_97448347.f_09748618;
      C_88708284[] inventory = player.f_29439708.f_35249023;
      int hotbar = 0;
      int reserve = 0;
      int split = C_87542771.m_54256725();

      for (int i = 0; i < inventory.length; i++) {
         C_88708284 stack = inventory[i];
         if (stack != null && stack.f_60602012 > 0 && stack.m_23235460() == C_97448347.f_33874951) {
            if (i < split) {
               hotbar += stack.f_60602012;
            } else {
               reserve += stack.f_60602012;
            }
         }
      }

      this.setCount(ArrowsHud.Source.INVENTORY, hotbar + reserve);
      this.setCount(ArrowsHud.Source.HOTBAR, hotbar);
      this.setCount(ArrowsHud.Source.RESERVE, reserve);
      this.unlimited = this.holdingBow
         && (player.f_77844715.f_63336874 || hotbar + reserve > 0 && C_47465897.m_17657909(C_24720596.f_30727397.f_24269289, held) > 0);
   }

   private void setCount(ArrowsHud.Source source, int amount) {
      int index = source.ordinal();
      if (this.totals[index] != amount) {
         this.totals[index] = amount;
         this.counts[index] = Integer.toString(amount);
         if (source == ArrowsHud.Source.INVENTORY) {
            this.unlimitedCount = "∞ " + this.counts[index];
         }
      }
   }

   private boolean showInfinity() {
      return this.source.get() == ArrowsHud.Source.INVENTORY && this.infinity.get() && this.unlimited;
   }

   @Override
   boolean hasContent() {
      return (!this.bowOnly.get() || this.holdingBow) && (!this.hideEmpty.get() || this.totals[this.source.get().ordinal()] > 0 || this.showInfinity());
   }

   @Override
   void present(boolean preview) {
      if (this.arrow == null) {
         this.arrow = new C_88708284(C_97448347.f_33874951);
      }

      this.item = this.arrow;
      ArrowsHud.Source selected = this.source.get();
      if (this.showLabel.get()) {
         this.label = selected.caption;
      }

      int index = selected.ordinal();
      boolean infinite = !preview && this.showInfinity();
      this.value = preview ? "24" : (infinite ? this.unlimitedCount : this.counts[index]);
      if (!infinite && (preview ? 24 : this.totals[index]) < this.warning.getInt()) {
         this.valueColor = this.warningColor.get();
      }
   }

   private static enum Source {
      INVENTORY("Entire inventory", "Arrows"),
      HOTBAR("Hotbar", "Hotbar"),
      RESERVE("Outside hotbar", "Reserve");

      private final String label;
      private final String caption;

      private Source(String label, String caption) {
         this.label = label;
         this.caption = caption;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
