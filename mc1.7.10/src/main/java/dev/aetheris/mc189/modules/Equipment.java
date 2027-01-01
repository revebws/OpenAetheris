package dev.aetheris.mc189.modules;

import dev.aetheris.mc189.game.Game;
import net.minecraft.unmapped.C_24720596;
import net.minecraft.unmapped.C_74087615;
import net.minecraft.unmapped.C_79370641;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

final class Equipment {
   private static final int MAX_ENCHANTS = 6;
   private static final int[] EMPTY = new int[0];
   private int[] enchantKeys = EMPTY;
   private int enchantCount;
   private int extra;
   private int max;
   private int remaining;
   private int count;
   private String points = "";
   private String number = "";
   private String percent = "";
   private String amount = "";
   private String[] abbreviations;
   private String[] names;
   private String more = "";
   C_88708284 stack;
   float fraction;

   void sample(C_88708284 item, int quantity, int limit, boolean fullNames, boolean refreshNames) {
      if (isEmpty(item)) {
         this.stack = null;
         this.enchantCount = 0;
      } else {
         this.stack = item;
         int maximum = item.m_47232453() ? item.m_74550539() : 0;
         int left = maximum - Math.clamp((long)item.m_30227787(), 0, maximum);
         if (maximum != this.max || left != this.remaining) {
            this.remaining = left;
            this.max = maximum;
            this.fraction = this.max == 0 ? 0.0F : (float)left / this.max;
            this.number = Integer.toString(left);
            this.points = this.number + "/" + this.max;
            this.percent = (this.max == 0 ? 0L : 100L * left / this.max) + "%";
         }

         if (this.count != quantity) {
            this.count = quantity;
            this.amount = "x" + this.count;
         }

         if (limit > 0) {
            this.readEnchants(item, limit, fullNames, refreshNames);
         } else {
            this.enchantCount = 0;
         }
      }
   }

   static boolean isEmpty(C_88708284 stack) {
      return stack == null || stack.f_60602012 <= 0 || stack.m_23235460() == null;
   }

   boolean damageable() {
      return this.stack != null && this.max > 0;
   }

   boolean unbreakable() {
      return this.stack != null && this.max == 0 && this.stack.m_74550539() > 0;
   }

   String value(Equipment.Format format) {
      if (this.stack == null || format == Equipment.Format.OFF) {
         return "";
      } else if (this.max == 0) {
         return this.unbreakable() ? "∞" : this.amount;
      } else {
         return switch (format) {
            case PERCENT -> this.percent;
            case REMAINING -> this.number;
            case POINTS -> this.points;
            case OFF -> "";
         };
      }
   }

   String amount() {
      return this.amount;
   }

   int durabilityColor() {
      int green = Math.round(113.0F + 110.0F * Math.min(1.0F, this.fraction * 2.0F));
      int red = Math.round(255.0F - 138.0F * Math.max(0.0F, this.fraction * 2.0F - 1.0F));
      int blue = Math.round(105.0F + 50.0F * this.fraction);
      return 0xFF000000 | red << 16 | green << 8 | blue;
   }

   int lines() {
      return this.enchantCount + (this.enchantCount > 0 && this.extra > 0 ? 1 : 0);
   }

   String line(int index, boolean full) {
      return index == this.enchantCount ? this.more : (full && this.names[index] != null ? this.names[index] : this.abbreviations[index]);
   }

   private void readEnchants(C_88708284 item, int limit, boolean fullNames, boolean refreshNames) {
      C_74087615 tag = item.m_26390291();
      if (tag != null && (tag.m_35587574("HideFlags") & 1) == 0) {
         C_79370641 enchants = item.m_23235460() == C_97448347.f_26943714 ? C_97448347.f_26943714.m_06834973(item) : item.m_89329324();
         if (enchants != null && enchants.m_89439680() != 0) {
            if (this.enchantKeys == EMPTY) {
               this.enchantKeys = new int[6];
               this.abbreviations = new String[6];
               this.names = new String[6];
            }

            int read = 0;

            for (int i = 0; i < enchants.m_89439680() && read < Math.min(6, limit); i++) {
               C_74087615 enchant = enchants.m_41419071(i);
               int id = enchant.m_03599456("id");
               int level = enchant.m_03599456("lvl");
               C_24720596 type = Game.enchantment(id);
               if (type != null && level > 0) {
                  int key = id << 16 | level;
                  if (this.enchantKeys[read] != key) {
                     this.enchantKeys[read] = key;
                     this.abbreviations[read] = abbreviation(id) + level;
                     this.names[read] = null;
                  }

                  if (fullNames && (this.names[read] == null || refreshNames)) {
                     this.names[read] = PvpHud.plain(type.m_81087779(level));
                  }

                  read++;
               }
            }

            this.enchantCount = read;
            int hidden = Math.max(0, enchants.m_89439680() - limit);
            if (this.extra != hidden) {
               this.extra = hidden;
               this.more = "+" + hidden;
            }
         } else {
            this.enchantCount = 0;
         }
      } else {
         this.enchantCount = 0;
      }
   }

   private static String abbreviation(int id) {
      return switch (id) {
         case 0 -> "Prot";
         case 1 -> "FP";
         case 2 -> "FF";
         case 3 -> "BP";
         case 4 -> "Proj";
         case 5 -> "Resp";
         case 6 -> "Aqua";
         case 7 -> "Th";
         case 8 -> "DS";
         default -> "?";
         case 16 -> "Sh";
         case 17 -> "Sm";
         case 18 -> "BoA";
         case 19 -> "KB";
         case 20 -> "FA";
         case 21 -> "Loot";
         case 32 -> "Eff";
         case 33 -> "Silk";
         case 34 -> "Unb";
         case 35 -> "Fort";
         case 48 -> "Pow";
         case 49 -> "Pu";
         case 50 -> "Fl";
         case 51 -> "Inf";
         case 61 -> "Luck";
         case 62 -> "Lure";
      };
   }

   static C_88708284 example(C_88708284 item, int damage, C_24720596 enchantment, int level) {
      item.m_88755881(damage);
      item.m_46809080(enchantment, level);
      item.m_46809080(C_24720596.f_37266794, 3);
      return item;
   }

   static enum Format {
      PERCENT("Percent"),
      REMAINING("Remaining"),
      POINTS("Remaining / max"),
      OFF("Off");

      private final String label;

      private Format(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
