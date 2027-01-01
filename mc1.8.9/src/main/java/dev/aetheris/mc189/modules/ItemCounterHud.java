package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.hud.HudIcons;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_71827890;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;

final class ItemCounterHud extends PvpHud {
   private static final int SIZE = 16;
   private static final int KINDS = 12;
   private static final int[] PREVIEW = new int[]{128, 3, 4, 32, 2, 16, 48, 12, 4, 2, 1, 2};
   private final BooleanSetting blocks = this.add(new BooleanSetting("blocks", "Blocks", true));
   private final BooleanSetting gapples = this.add(new BooleanSetting("gapples", "Golden apples", true));
   private final BooleanSetting pearls = this.add(new BooleanSetting("pearls", "Ender pearls", true));
   private final BooleanSetting arrows = this.add(new BooleanSetting("arrows", "Arrows", false));
   private final BooleanSetting potions = this.add(new BooleanSetting("potions", "Potions", false));
   private final BooleanSetting throwables = this.add(new BooleanSetting("throwables", "Snowballs and eggs", false));
   private final BooleanSetting iron = this.add(new BooleanSetting("iron", "Iron", false));
   private final BooleanSetting gold = this.add(new BooleanSetting("gold", "Gold", false));
   private final BooleanSetting diamonds = this.add(new BooleanSetting("diamonds", "Diamonds", false));
   private final BooleanSetting emeralds = this.add(new BooleanSetting("emeralds", "Emeralds", false));
   private final BooleanSetting tnt = this.add(new BooleanSetting("tnt", "TNT", false));
   private final BooleanSetting fireCharges = this.add(new BooleanSetting("fireCharges", "Fire charges", false));
   private final BooleanSetting[] wanted = new BooleanSetting[]{
      this.blocks,
      this.gapples,
      this.pearls,
      this.arrows,
      this.potions,
      this.throwables,
      this.iron,
      this.gold,
      this.diamonds,
      this.emeralds,
      this.tnt,
      this.fireCharges
   };
   private final EnumSetting<ItemCounterHud.Layout> layout = this.add(new EnumSetting<>("layout", "Layout", ItemCounterHud.Layout.HORIZONTAL));
   private final BooleanSetting hideZero = this.add(new BooleanSetting("hideZero", "Hide items you have none of", true));
   private final int[] counts = new int[12];
   private final String[] texts = new String[12];
   private final int[] textCounts = new int[12];
   private final int[] shown = new int[12];
   private final int[] widths = new int[12];
   private C_88708284[] icons;
   private C_88708284 carried;
   private C_88708284 exampleBlock;
   private int rows;
   private int textWidth;
   private boolean preview;

   ItemCounterHud() {
      super("itemcounter", "Item Counter", "Count blocks, golden apples, iron, gold and other items you carry.", Anchor.BOTTOM_RIGHT, -0.087F, -0.03F);
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      Arrays.fill(this.counts, 0);
      C_88708284 held = player.m_68650840();
      C_88708284 block = held != null && held.f_60602012 > 0 && kind(held.m_23235460()) == 0 ? held : null;

      for (C_88708284 stack : player.f_29439708.f_35249023) {
         if (stack != null && stack.f_60602012 > 0) {
            int kind = kind(stack.m_23235460());
            if (kind >= 0) {
               this.counts[kind] = this.counts[kind] + stack.f_60602012;
               if (kind == 0 && block == null) {
                  block = stack;
               }
            }
         }
      }

      this.carried = block;
   }

   int[] counts() {
      return this.counts;
   }

   C_98888256 block() {
      return this.icons[0].m_23235460();
   }

   private static int kind(C_98888256 item) {
      if (item instanceof C_71827890) {
         C_81592558 block = ((C_71827890)item).m_96251309();
         if (block == C_53524147.f_21795054) {
            return 10;
         } else {
            return !block.m_76696200() && block != C_53524147.f_75048302 ? -1 : 0;
         }
      } else if (item == C_97448347.f_75193511) {
         return 1;
      } else if (item == C_97448347.f_77023302) {
         return 2;
      } else if (item == C_97448347.f_33874951) {
         return 3;
      } else if (item == C_97448347.f_31382395) {
         return 4;
      } else if (item == C_97448347.f_82300519 || item == C_97448347.f_06239349) {
         return 5;
      } else if (item == C_97448347.f_80605201) {
         return 6;
      } else if (item == C_97448347.f_38743102) {
         return 7;
      } else if (item == C_97448347.f_74174800) {
         return 8;
      } else if (item == C_97448347.f_23360342) {
         return 9;
      } else {
         return item == C_97448347.f_46810376 ? 11 : -1;
      }
   }

   private boolean wanted(int kind) {
      return this.wanted[kind].get();
   }

   @Override
   boolean hasContent() {
      for (int k = 0; k < 12; k++) {
         if (this.wanted(k) && (!this.hideZero.get() || this.counts[k] > 0)) {
            return true;
         }
      }

      return false;
   }

   @Override
   public void update(HudCanvas canvas) {
      this.preview = !this.ready || !this.hasContent();
      if (!this.preview || isEditorPreview()) {
         if (this.icons == null) {
            this.icons = new C_88708284[]{
               new C_88708284(C_53524147.f_06064716),
               new C_88708284(C_97448347.f_75193511),
               new C_88708284(C_97448347.f_77023302),
               new C_88708284(C_97448347.f_33874951),
               new C_88708284(C_97448347.f_31382395, 1, 16421),
               new C_88708284(C_97448347.f_82300519),
               new C_88708284(C_97448347.f_80605201),
               new C_88708284(C_97448347.f_38743102),
               new C_88708284(C_97448347.f_74174800),
               new C_88708284(C_97448347.f_23360342),
               new C_88708284(C_53524147.f_21795054),
               new C_88708284(C_97448347.f_46810376)
            };
            this.exampleBlock = this.icons[0];
         }

         this.icons[0] = !this.preview && this.carried != null ? this.carried : this.exampleBlock;
         this.rows = 0;
         this.textWidth = 0;

         for (int k = 0; k < 12; k++) {
            int n = this.preview ? PREVIEW[k] : this.counts[k];
            if (this.wanted(k) && (this.preview || !this.hideZero.get() || n != 0)) {
               if (this.texts[k] == null || this.textCounts[k] != n) {
                  this.texts[k] = Integer.toString(n);
                  this.textCounts[k] = n;
               }

               this.widths[this.rows] = canvas.textWidth(this.texts[k]);
               this.textWidth = Math.max(this.textWidth, this.widths[this.rows]);
               this.shown[this.rows++] = k;
            }
         }

         if (this.layout.get() == ItemCounterHud.Layout.VERTICAL) {
            this.getElement().setSize(18 + this.textWidth + 8, Math.max(1, this.rows) * 18 - 2 + 8);
         } else {
            int width = 0;

            for (int i = 0; i < this.rows; i++) {
               width += (i > 0 ? 6 : 0) + 16 + 2 + this.widths[i];
            }

            this.getElement().setSize(width + 8, 24.0F);
         }
      }
   }

   @Override
   void drawContent(HudCanvas canvas) {
      boolean vertical = this.layout.get() == ItemCounterHud.Layout.VERTICAL;
      float x = 4.0F;
      float y = 4.0F;

      for (int i = 0; i < this.rows; i++) {
         int k = this.shown[i];
         HudIcons.item(canvas, this.icons[k], x, y, 16.0F, false);
         this.text(canvas, this.texts[k], x + 16.0F + 2.0F, y + (16 - canvas.fontHeight()) / 2.0F + 1.0F, this.textColor.get());
         if (vertical) {
            y += 18.0F;
         } else {
            x += 18 + this.widths[i] + 6;
         }
      }
   }

   private static enum Layout {
      VERTICAL("Vertical"),
      HORIZONTAL("Horizontal");

      private final String label;

      private Layout(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
