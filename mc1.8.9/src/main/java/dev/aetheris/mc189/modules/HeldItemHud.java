package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class HeldItemHud extends ItemReadoutHud {
   private final BooleanSetting showName = this.add(new BooleanSetting("showName", "Show item name", true));
   private final BooleanSetting showEmpty = this.add(new BooleanSetting("showEmpty", "Show empty hand", false));
   private final BooleanSetting shine = this.add(new BooleanSetting("glint", "Enchantment glint", true))
      .visibleWhen(() -> this.icon.get() != ItemReadoutHud.Icon.OFF);
   private final EnumSetting<HeldItemHud.Detail> detail = this.add(new EnumSetting<>("detail", "Show", HeldItemHud.Detail.DURABILITY));
   private final EnumSetting<Equipment.Format> format = this.add(new EnumSetting<>("durability", "Durability", Equipment.Format.POINTS))
      .visibleWhen(this::durability);
   private final BooleanSetting bar = this.add(new BooleanSetting("bar", "Durability bar", true)).visibleWhen(this::durability);
   private final ColorSetting barColor = this.add(new ColorSetting("barColor", "Bar color", -7426049, false))
      .visibleWhen(() -> this.durability() && this.bar.get());
   private final SliderSetting warning = this.add(new SliderSetting("warning", "Warn below", 15.0, 0.0, 50.0, 1.0).suffix("%")).visibleWhen(this::durability);
   private final EnumSetting<HeldItemHud.Enchants> enchants = this.add(new EnumSetting<>("enchantments", "Enchantments", HeldItemHud.Enchants.OFF));
   private final SliderSetting limit = this.add(new SliderSetting("maxEnchants", "Maximum enchantments", 3.0, 1.0, 6.0, 1.0))
      .visibleWhen(() -> this.enchants.get() != HeldItemHud.Enchants.OFF);
   private final ColorSetting enchantmentColor = this.add(new ColorSetting("enchantmentColor", "Enchantment color", -3492869, false))
      .visibleWhen(() -> this.enchants.get() != HeldItemHud.Enchants.OFF);
   private final Equipment selected = new Equipment();
   private final Equipment preview = new Equipment();
   private int previousDamage;
   private int refresh;
   private String name = "";
   private int previousTotal;
   private int previousCount;
   private String both = "";
   private HeldItemHud.Detail previewMode;
   private HeldItemHud.Enchants previewNames;
   private int previewLimit;
   private String previewName;

   HeldItemHud() {
      super("held_item", "Held Item", "Show the selected item's durability, stack, inventory count and enchantments.", Anchor.BOTTOM_CENTER, 0.0F, -0.2F);
   }

   private boolean durability() {
      return this.detail.get() == HeldItemHud.Detail.DURABILITY;
   }

   private int enchantLimit() {
      return this.enchants.get() == HeldItemHud.Enchants.OFF ? 0 : this.limit.getInt();
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      C_88708284 held = player.m_68650840();
      if (Equipment.isEmpty(held)) {
         this.selected.stack = null;
      } else {
         boolean refreshName = held != this.selected.stack || this.previousDamage != held.m_30227787() || this.refresh-- <= 0;
         if (refreshName || held.m_26072430()) {
            this.name = itemName(held);
            this.previousDamage = held.m_30227787();
            this.refresh = 19;
         }

         int count = held.f_60602012;
         if (this.detail.get() == HeldItemHud.Detail.INVENTORY || this.detail.get() == HeldItemHud.Detail.BOTH) {
            count = countMatching(player.f_29439708.f_35249023, held);
            if (this.detail.get() == HeldItemHud.Detail.BOTH && (this.previousCount != held.f_60602012 || this.previousTotal != count)) {
               this.both = "x" + held.f_60602012 + "/" + count;
               this.previousCount = held.f_60602012;
               this.previousTotal = count;
            }
         }

         this.selected.sample(held, count, this.enchantLimit(), this.enchants.get() == HeldItemHud.Enchants.FULL, refreshName);
      }
   }

   private static String itemName(C_88708284 stack) {
      String text = plain(stack.m_33380262()).strip();
      if (text.isEmpty()) {
         text = plain(stack.m_23235460().m_73730785(stack));
      }

      return text.codePointCount(0, text.length()) <= 28 ? text : text.substring(0, text.offsetByCodePoints(0, 25)) + "...";
   }

   private static int countMatching(C_88708284[] inventory, C_88708284 selected) {
      int total = 0;

      for (C_88708284 stack : inventory) {
         if (stack != null
            && stack.f_60602012 > 0
            && stack.m_23235460() == selected.m_23235460()
            && (!stack.m_80047640() || stack.m_21098843() == selected.m_21098843())
            && C_88708284.m_25487894(stack, selected)) {
            total += stack.f_60602012;
         }
      }

      return total;
   }

   @Override
   boolean hasContent() {
      return this.selected.stack != null || this.showEmpty.get();
   }

   @Override
   void clearSession() {
      super.clearSession();
      this.selected.stack = null;
      this.name = "";
   }

   private Equipment preview() {
      if (this.previewMode != this.detail.get() || this.previewNames != this.enchants.get() || this.previewLimit != this.enchantLimit()) {
         this.previewMode = this.detail.get();
         this.previewNames = this.enchants.get();
         this.previewLimit = this.enchantLimit();
         C_88708284 example = this.durability()
            ? Equipment.example(new C_88708284(C_97448347.f_77207181), 671, C_24720596.f_73649798, 5)
            : new C_88708284(C_53524147.f_57569845, 48);
         this.preview
            .sample(
               example,
               this.previewMode == HeldItemHud.Detail.INVENTORY ? 112 : example.f_60602012,
               this.previewLimit,
               this.previewNames == HeldItemHud.Enchants.FULL,
               true
            );
         this.previewName = itemName(example);
      }

      return this.preview;
   }

   @Override
   void present(boolean example) {
      Equipment slot = example ? this.preview() : this.selected;
      if (slot.stack == null) {
         this.label = "Empty hand";
      } else {
         this.item = slot.stack;
         this.glint = this.shine.get();
         if (this.showName.get()) {
            this.label = example ? this.previewName : this.name;
         }
         this.value = switch ((HeldItemHud.Detail)this.detail.get()) {
            case DURABILITY -> slot.damageable() ? slot.value(this.format.get()) : slot.value(Equipment.Format.REMAINING);
            case STACK, INVENTORY -> slot.amount();
            case BOTH -> example ? "x48/112" : this.both;
         };
         if (this.value.isEmpty() && this.label.isEmpty() && this.icon.get() == ItemReadoutHud.Icon.OFF && !this.bar.get() && slot.lines() == 0) {
            this.label = example ? this.previewName : this.name;
         }

         if (this.durability() && slot.damageable()) {
            boolean low = slot.fraction * 100.0F < this.warning.getInt();
            if (low) {
               this.valueColor = -35185;
            }

            if (this.bar.get()) {
               this.meterColor = low ? -35185 : this.barColor.get();
               this.progress = slot.fraction;
            }
         }

         if (this.enchants.get() != HeldItemHud.Enchants.OFF) {
            this.enchantments = slot;
            this.fullNames = this.enchants.get() == HeldItemHud.Enchants.FULL;
            this.enchantColor = this.enchantmentColor.get();
         }
      }
   }

   private static enum Detail {
      DURABILITY("Durability / stack"),
      STACK("Selected stack"),
      INVENTORY("Matching inventory"),
      BOTH("Stack / inventory");

      private final String label;

      private Detail(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }

   private static enum Enchants {
      OFF("Off"),
      SHORT("Abbreviated"),
      FULL("Full names");

      private final String label;

      private Enchants(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
