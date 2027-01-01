package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.hud.HudIcons;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class ArmorHud extends PvpHud {
   private static final int SIZE = 16;
   private static final int HAND = 4;
   private static final String[] EMPTY = new String[]{"H", "C", "L", "B", "-"};
   private final EnumSetting<ArmorHud.Layout> layout = this.add(new EnumSetting<>("layout", "Layout", ArmorHud.Layout.HORIZONTAL));
   private final BooleanSetting reverse = this.add(new BooleanSetting("reverse", "Reverse order", false));
   private final BooleanSetting right = this.add(new BooleanSetting("right", "Icons on right", false))
      .visibleWhen(() -> this.layout.get() == ArmorHud.Layout.VERTICAL);
   private final BooleanSetting above = this.add(new BooleanSetting("above", "Details above icons", false))
      .visibleWhen(() -> this.layout.get() == ArmorHud.Layout.HORIZONTAL);
   private final SliderSetting spacing = this.add(new SliderSetting("spacing", "Slot spacing", 4.0, 1.0, 12.0, 1.0).suffix(" px"));
   private final BooleanSetting separate = this.add(new BooleanSetting("separate", "Separate backgrounds", false)).visibleWhen(this.background::get);
   private final BooleanSetting[] enabled = new BooleanSetting[]{
      this.add(new BooleanSetting("helmet", "Helmet", true)),
      this.add(new BooleanSetting("chestplate", "Chestplate", true)),
      this.add(new BooleanSetting("leggings", "Leggings", true)),
      this.add(new BooleanSetting("boots", "Boots", true)),
      this.add(new BooleanSetting("held", "Main hand", true))
   };
   private final BooleanSetting emptySlots = this.add(new BooleanSetting("emptySlots", "Show empty slots", false));
   private final BooleanSetting glint = this.add(new BooleanSetting("glint", "Enchantment glint", true));
   private final EnumSetting<Equipment.Format> format = this.add(new EnumSetting<>("durability", "Durability", Equipment.Format.PERCENT));
   private final BooleanSetting hideUnbreakable = this.add(new BooleanSetting("hideUnbreakable", "Hide unbreakable durability", false))
      .visibleWhen(() -> this.format.get() != Equipment.Format.OFF);
   private final BooleanSetting bars = this.add(new BooleanSetting("bars", "Durability bars", true));
   private final BooleanSetting dynamic = this.add(new BooleanSetting("dynamic", "Color by durability", true)).visibleWhen(this::showsDurability);
   private final ColorSetting durabilityColor = this.add(new ColorSetting("durabilityColor", "Bar color", -7426049, false))
      .visibleWhen(() -> this.bars.get() && !this.dynamic.get());
   private final SliderSetting warning = this.add(new SliderSetting("warning", "Warn below", 15.0, 0.0, 50.0, 1.0).suffix("%"))
      .visibleWhen(this::showsDurability);
   private final ColorSetting warningColor = this.add(new ColorSetting("warningColor", "Warning color", -35185, false))
      .visibleWhen(() -> this.showsDurability() && this.warning.getInt() > 0);
   private final BooleanSetting enchantments = this.add(new BooleanSetting("enchantments", "Show enchantments", false));
   private final SliderSetting maxEnchants = this.add(new SliderSetting("maxEnchants", "Enchantments per item", 2.0, 1.0, 6.0, 1.0))
      .visibleWhen(this.enchantments::get);
   private final ColorSetting enchantmentColor = this.add(new ColorSetting("enchantmentColor", "Enchantment color", -3492869, false))
      .visibleWhen(this.enchantments::get);
   private final Equipment[] equipped = slots();
   private final Equipment[] visible = new Equipment[5];
   private final String[] values = new String[5];
   private final int[] indices = new int[5];
   private final int[] widths = new int[5];
   private Equipment[] preview;
   private int previewLimit;
   private int count;
   private int cellHeight;
   private int textWidth;
   private int valueHeight;
   private int barHeight;
   private int gutter;

   ArmorHud() {
      super("armor_hud", "Armor Status", "Track equipment, durability and enchantments.", Anchor.TOP_CENTER, 0.0F, 0.123F);
   }

   private static Equipment[] slots() {
      return new Equipment[]{new Equipment(), new Equipment(), new Equipment(), new Equipment(), new Equipment()};
   }

   private boolean showsDurability() {
      return this.format.get() != Equipment.Format.OFF || this.bars.get();
   }

   private int enchantLimit() {
      return this.enchantments.get() ? this.maxEnchants.getInt() : 0;
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      C_88708284[] armor = player.f_29439708.f_52412003;
      int limit = this.enchantLimit();

      for (int i = 0; i <= 4; i++) {
         C_88708284 stack = !this.enabled[i].get() ? null : (i == 4 ? player.m_68650840() : armor[3 - i]);
         this.equipped[i].sample(stack, stack == null ? 0 : stack.f_60602012, limit, false, false);
      }
   }

   @Override
   void clearSession() {
      super.clearSession();

      for (Equipment slot : this.equipped) {
         slot.stack = null;
      }

      this.count = 0;
   }

   private Equipment[] preview() {
      int limit = this.enchantLimit();
      if (this.preview == null) {
         this.preview = slots();
         this.preview[0].stack = Equipment.example(new C_88708284(C_97448347.f_79843933), 85, C_24720596.f_88357557, 4);
         this.preview[1].stack = Equipment.example(new C_88708284(C_97448347.f_28179182), 66, C_24720596.f_88357557, 4);
         this.preview[2].stack = Equipment.example(new C_88708284(C_97448347.f_96083412), 443, C_24720596.f_88357557, 3);
         this.preview[3].stack = Equipment.example(new C_88708284(C_97448347.f_26066323), 94, C_24720596.f_71526056, 4);
         this.preview[4].stack = Equipment.example(new C_88708284(C_97448347.f_77207181), 671, C_24720596.f_73649798, 5);
         this.previewLimit = -1;
      }

      if (limit != this.previewLimit) {
         for (Equipment slot : this.preview) {
            slot.sample(slot.stack, 1, limit, false, false);
         }

         this.previewLimit = limit;
      }

      return this.preview;
   }

   @Override
   boolean hasContent() {
      return this.count > 0;
   }

   @Override
   boolean drawBackground() {
      return !this.separate.get();
   }

   @Override
   public void update(HudCanvas canvas) {
      Equipment[] slots = this.equipped;
      if (isEditorPreview() && (!this.ready || slots[0].stack == null && slots[1].stack == null && slots[2].stack == null && slots[3].stack == null)) {
         slots = this.preview();
      }

      boolean vertical = this.layout.get() == ArmorHud.Layout.VERTICAL;
      int totalWidth = 0;
      int maxLines = 0;
      this.textWidth = 0;
      this.count = 0;
      boolean anyBars = false;
      boolean anyValues = false;

      for (int i = 0; i <= 4; i++) {
         int index = this.reverse.get() ? 4 - i : i;
         Equipment slot = slots[index];
         if (this.enabled[index].get() && (slot.stack != null || this.emptySlots.get())) {
            this.visible[this.count] = slot;
            this.indices[this.count] = index;
            String value = this.hideUnbreakable.get() && slot.unbreakable() ? "" : slot.value(this.format.get());
            this.values[this.count] = value;
            int w = canvas.textWidth(value);
            anyValues |= !value.isEmpty();
            anyBars |= slot.damageable() && this.bars.get();
            if (slot.damageable() && this.format.get() == Equipment.Format.PERCENT) {
               w = Math.max(w, canvas.textWidth("100%"));
            }

            if (slot.stack != null && this.enchantments.get()) {
               maxLines = Math.max(maxLines, slot.lines());

               for (int line = 0; line < slot.lines(); line++) {
                  w = Math.max(w, canvas.textWidth(slot.line(line, false)));
               }
            }

            this.textWidth = Math.max(this.textWidth, w);
            this.widths[this.count] = Math.max(w, 16);
            totalWidth += this.widths[this.count++];
         }
      }

      if (this.count == 0) {
         if (isEditorPreview()) {
            this.getElement().setSize(canvas.textWidth(this.getName()) + 8, canvas.fontHeight() + 8);
         }
      } else {
         this.valueHeight = anyValues ? canvas.fontHeight() + 1 : 0;
         this.barHeight = anyBars ? 4 : 0;
         int details = this.valueHeight + maxLines * (canvas.fontHeight() + 1);
         this.gutter = this.spacing.getInt() + (this.background.get() && this.separate.get() ? 8 : 0);
         int gutters = (this.count - 1) * this.gutter;
         if (vertical) {
            if (anyBars && this.textWidth > 0) {
               this.textWidth = Math.max(this.textWidth, 24);
            }

            this.cellHeight = this.textWidth > 0 ? Math.max(16, details + this.barHeight) : 16 + this.barHeight;
            this.getElement().setSize(24 + (this.textWidth > 0 ? this.textWidth + 4 : 0), 8 + this.count * this.cellHeight + gutters);
         } else {
            this.cellHeight = 16 + details + this.barHeight;
            this.getElement().setSize(8 + totalWidth + gutters, 8 + this.cellHeight);
         }
      }
   }

   @Override
   void drawContent(HudCanvas canvas) {
      if (this.count == 0) {
         this.text(canvas, this.getName(), 4.0F, 4.0F, -4931887);
      } else {
         boolean vertical = this.layout.get() == ArmorHud.Layout.VERTICAL;
         boolean top = !vertical && this.above.get();
         int x = 4;
         int y = 4;

         for (int i = 0; i < this.count; i++) {
            if (this.background.get() && this.separate.get()) {
               float width = vertical ? this.getElement().getWidth() : this.widths[i] + 8;
               this.drawBox(canvas, x - 4, y - 4, width, this.cellHeight + 8, this.backgroundColor.get());
            }

            Equipment slot = this.visible[i];
            boolean side = vertical && this.textWidth > 0;
            int w = side ? this.textWidth : this.widths[i];
            int iconX = side ? x + (this.right.get() ? w + 4 : 0) : x + (w - 16) / 2;
            int iconY = side ? y + (this.cellHeight - 16) / 2 : (top ? y + this.cellHeight - 16 : y);
            if (slot.stack == null) {
               canvas.fillRect(iconX, iconY, iconX + 16, iconY + 16, 1448765825);
               this.centered(canvas, EMPTY[this.indices[i]], iconX + 8.0F, iconY + (16 - canvas.fontHeight()) / 2, -4931887);
            } else {
               HudIcons.item(canvas, slot.stack, iconX, iconY, 16.0F, this.glint.get());
               int labelX = side && !this.right.get() ? x + 16 + 4 : x;
               int lines = this.enchantments.get() ? slot.lines() : 0;
               int height = this.valueHeight + lines * (canvas.fontHeight() + 1) + this.barHeight;
               int labelY = side ? y + (this.cellHeight - height) / 2 : (top ? y : y + 16 + 1);
               boolean low = slot.damageable() && slot.fraction * 100.0F < this.warning.getInt();
               int color = low ? this.warningColor.get() : (this.dynamic.get() && slot.damageable() ? slot.durabilityColor() : this.textColor.get());
               String value = this.values[i];
               if (!value.isEmpty()) {
                  this.drawLine(canvas, value, labelX, labelY, w, color, side);
               }

               labelY += this.valueHeight;
               if (slot.damageable() && this.bars.get()) {
                  int barColor = !low && !this.dynamic.get() ? this.durabilityColor.get() : color;
                  meter(canvas, labelX, labelY + 1, w, slot.fraction, barColor);
               }

               labelY += this.barHeight;

               for (int line = 0; line < lines; line++) {
                  this.drawLine(canvas, slot.line(line, false), labelX, labelY, w, this.enchantmentColor.get(), side);
                  labelY += canvas.fontHeight() + 1;
               }
            }

            if (vertical) {
               y += this.cellHeight + this.gutter;
            } else {
               x += this.widths[i] + this.gutter;
            }
         }
      }
   }

   private void drawLine(HudCanvas canvas, String line, int x, int y, int width, int color, boolean side) {
      if (side) {
         this.text(canvas, line, this.right.get() ? x + width - canvas.textWidth(line) : x, y, color);
      } else {
         this.centered(canvas, line, x + width * 0.5F, y, color);
      }
   }

   private static enum Layout {
      HORIZONTAL,
      VERTICAL;

      @Override
      public String toString() {
         return this == HORIZONTAL ? "Horizontal" : "Vertical";
      }
   }
}
