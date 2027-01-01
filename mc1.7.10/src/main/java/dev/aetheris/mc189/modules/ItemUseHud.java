package dev.aetheris.mc189.modules;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.hud.Anchor;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_51467731;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;
import net.minecraft.unmapped.C_98888256;

final class ItemUseHud extends ItemReadoutHud {
   private final BooleanSetting bow = this.add(new BooleanSetting("bow", "Bow power", true));
   private final BooleanSetting consumables = this.add(new BooleanSetting("consumables", "Eating and drinking", true));
   private final BooleanSetting blocking = this.add(new BooleanSetting("blocking", "Sword blocking", true));
   private final BooleanSetting showLabel = this.add(new BooleanSetting("showLabel", "Show action", true))
      .visibleWhen(() -> this.bow.get() || this.consumables.get());
   private final BooleanSetting shine = this.add(new BooleanSetting("glint", "Enchantment glint", true))
      .visibleWhen(() -> this.icon.get() != ItemReadoutHud.Icon.OFF);
   private final EnumSetting<ItemUseHud.Display> display = this.add(new EnumSetting<>("display", "Progress", ItemUseHud.Display.AUTO))
      .visibleWhen(() -> this.bow.get() || this.consumables.get());
   private final BooleanSetting bar = this.add(new BooleanSetting("bar", "Progress bar", true)).visibleWhen(() -> this.bow.get() || this.consumables.get());
   private final ColorSetting barColor = this.add(new ColorSetting("barColor", "Bar color", -6440705, false))
      .visibleWhen(() -> (this.bow.get() || this.consumables.get()) && this.bar.get());
   private final ColorSetting chargedColor = this.add(new ColorSetting("chargedColor", "Full charge color", -9182547, false)).visibleWhen(this.bow::get);
   private C_51467731 action = C_51467731.f_52374715;
   private C_88708284 active;
   private C_88708284 example;
   private C_51467731 previewAction;
   private int remaining = -1;
   private int percent = -1;
   private float completion;
   private String ticks;
   private String seconds;
   private String power;

   ItemUseHud() {
      super("item_use", "Item Use", "Track bow charge, eating, drinking and sword blocking.", Anchor.BOTTOM_CENTER, 0.0F, -0.315F);
   }

   @Override
   void clearSession() {
      super.clearSession();
      this.active = null;
      this.action = C_51467731.f_52374715;
   }

   @Override
   void sample(Minecraft mc, C_57778754 player) {
      this.active = player.m_60923905();
      this.action = this.active != null && this.active.f_60602012 > 0 ? this.active.m_34822152() : C_51467731.f_52374715;
      int left;
      if (this.action == C_51467731.f_91029082) {
         int elapsed = Math.clamp((long)player.m_42839784(), 0, 20);
         left = 20 - elapsed;
         float draw = elapsed / 20.0F;
         this.completion = (draw * draw + 2.0F * draw) / 3.0F;
      } else {
         if (this.action != C_51467731.f_37063333 && this.action != C_51467731.f_28682570) {
            return;
         }

         int duration = Math.max(1, this.active.m_56605398());
         left = Math.clamp((long)player.m_91163182(), 0, duration);
         this.completion = 1.0F - (float)left / duration;
      }

      if (left != this.remaining) {
         this.remaining = left;
         this.ticks = left + "t";
         int part = left % 20 * 5;
         this.seconds = left / 20 + (part < 10 ? ".0" : ".") + part + "s";
      }

      int current = Math.round(this.completion * 100.0F);
      if (current != this.percent) {
         this.percent = current;
         this.power = current + "%";
      }
   }

   @Override
   boolean hasContent() {
      return switch (this.action) {
         case f_91029082 -> this.bow.get();
         case f_37063333, f_28682570 -> this.consumables.get();
         case f_88008583 -> this.blocking.get();
         default -> false;
      };
   }

   @Override
   void present(boolean preview) {
      C_51467731 shown = this.action;
      if (preview) {
         shown = this.bow.get() ? C_51467731.f_91029082 : (this.consumables.get() ? C_51467731.f_37063333 : C_51467731.f_88008583);
         if (this.previewAction != shown) {
            this.previewAction = shown;

            this.example = new C_88708284((C_98888256)(switch (shown) {
               case f_91029082 -> C_97448347.f_09748618;
               case f_37063333 -> C_97448347.f_75193511;
               default -> C_97448347.f_77207181;
            }));
         }
      }

      this.item = preview ? this.example : this.active;
      this.glint = this.shine.get();
      if (shown == C_51467731.f_88008583) {
         this.label = "Blocking";
      } else {
         boolean drawing = shown == C_51467731.f_91029082;
         ItemUseHud.Display mode = this.display.get() == ItemUseHud.Display.AUTO
            ? (drawing ? ItemUseHud.Display.PERCENT : ItemUseHud.Display.SECONDS)
            : this.display.get();
         if (this.showLabel.get()) {
            this.label = drawing ? (mode == ItemUseHud.Display.PERCENT ? "Bow power" : "Bow charge") : (shown == C_51467731.f_37063333 ? "Eating" : "Drinking");
         }

         switch (mode) {
            case SECONDS:
               this.value = preview ? (drawing ? "0.30s" : "0.60s") : this.seconds;
               this.reserve = "0.00s";
               break;
            case TICKS:
               this.value = preview ? (drawing ? "6t" : "12t") : this.ticks;
               this.reserve = "00t";
               break;
            default:
               this.value = preview ? "63%" : this.power;
               this.reserve = "100%";
         }

         if (this.bar.get()) {
            this.progress = preview ? (drawing ? 0.63F : 0.625F) : this.completion;
            this.meterColor = this.barColor.get();
         }

         if (!preview && drawing && this.remaining == 0) {
            this.valueColor = this.meterColor = this.chargedColor.get();
         }
      }
   }

   private static enum Display {
      AUTO("Power / time"),
      PERCENT("Percent"),
      SECONDS("Seconds left"),
      TICKS("Ticks left");

      private final String label;

      private Display(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
