package dev.aetheris.mc189.gui;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.mixin.GuiOptionsRowRowAccessor;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_38554624;
import net.minecraft.unmapped.C_85125467;
import net.minecraft.unmapped.C_39943829.C_51567898;

public final class VanillaOptions {
   public static final int WIDTH = 150;
   public static final int HEIGHT = 20;

   private VanillaOptions() {
   }

   public static C_85125467 create(int id, int x, int y, Setting<?> setting) {
      if (setting instanceof BooleanSetting || setting instanceof EnumSetting) {
         return new VanillaOptions.Button(id, x, y, setting);
      } else {
         return setting instanceof SliderSetting ? new VanillaOptions.Slider(id, x, y, (SliderSetting)setting) : null;
      }
   }

   public static Setting<?> settingOf(C_85125467 b) {
      if (b instanceof VanillaOptions.Button) {
         return ((VanillaOptions.Button)b).setting;
      } else {
         return b instanceof VanillaOptions.Slider ? ((VanillaOptions.Slider)b).setting : null;
      }
   }

   public static void refresh(C_85125467 b) {
      if (b instanceof VanillaOptions.Button) {
         ((VanillaOptions.Button)b).refresh();
      } else if (b instanceof VanillaOptions.Slider) {
         ((VanillaOptions.Slider)b).refresh();
      }
   }

   public static void appendRows(List<C_51567898> rows, List<C_85125467> buttons, int left, boolean fillGap) {
      int i = 0;
      if (fillGap && !buttons.isEmpty() && !rows.isEmpty()) {
         C_51567898 last = rows.get(rows.size() - 1);
         GuiOptionsRowRowAccessor slots = (GuiOptionsRowRowAccessor)last;
         if (slots.aetheris$first() != null && slots.aetheris$second() == null) {
            C_85125467 b = buttons.get(0);
            b.f_99054304 = left + 160;
            rows.set(rows.size() - 1, new C_51567898(slots.aetheris$first(), b));
            i = 1;
         }
      }

      while (i < buttons.size()) {
         C_85125467 a = buttons.get(i);
         a.f_99054304 = left;
         C_85125467 b = i + 1 < buttons.size() ? buttons.get(i + 1) : null;
         if (b != null) {
            b.f_99054304 = left + 160;
         }

         rows.add(new C_51567898(a, b));
         i += 2;
      }
   }

   public static final class Button extends C_85125467 {
      private final Setting<?> setting;
      private int shownState = Integer.MIN_VALUE;

      Button(int id, int x, int y, Setting<?> setting) {
         super(id, x, y, 150, 20, "");
         this.setting = setting;
         this.refresh();
      }

      private int state() {
         if (this.setting instanceof BooleanSetting) {
            return ((BooleanSetting)this.setting).get() ? 1 : 0;
         } else {
            return ((EnumSetting)this.setting).get().ordinal();
         }
      }

      void refresh() {
         this.f_89460239 = this.setting.isUsable();
         int s = this.state();
         if (s != this.shownState) {
            this.shownState = s;
            String value = this.setting instanceof BooleanSetting
               ? C_38554624.m_54126296(s == 1 ? "options.on" : "options.off")
               : ((EnumSetting)this.setting).get().toString();
            this.f_35112386 = this.setting.getName() + ": " + value;
         }
      }

      @Override
      public boolean m_07260289(Minecraft mc, int mouseX, int mouseY) {
         if (!super.m_07260289(mc, mouseX, mouseY)) {
            return false;
         } else {
            if (this.setting instanceof BooleanSetting) {
               ((BooleanSetting)this.setting).toggle();
            } else {
               ((EnumSetting)this.setting).cycle(1);
            }

            this.refresh();
            return true;
         }
      }

      @Override
      public void m_43811351(Minecraft mc, int mouseX, int mouseY) {
         this.refresh();
         super.m_43811351(mc, mouseX, mouseY);
      }
   }

   public static final class Link extends C_85125467 {
      private final Runnable open;

      public Link(int id, int x, int y, String name, Runnable open) {
         super(id, x, y, 150, 20, name + "...");
         this.open = open;
      }

      @Override
      public boolean m_07260289(Minecraft mc, int mouseX, int mouseY) {
         if (!super.m_07260289(mc, mouseX, mouseY)) {
            return false;
         } else {
            this.m_33490682(mc.m_08508000());
            this.open.run();
            return true;
         }
      }
   }

   public static final class Slider extends C_85125467 {
      private final SliderSetting setting;
      private boolean dragging;
      private double shownValue = Double.NaN;

      Slider(int id, int x, int y, SliderSetting setting) {
         super(id, x, y, 150, 20, "");
         this.setting = setting;
         this.refresh();
      }

      void refresh() {
         this.f_89460239 = this.setting.isUsable();
         double v = this.setting.get();
         if (v != this.shownValue) {
            this.shownValue = v;
            this.f_35112386 = this.setting.getName() + ": " + Widgets.Slider.format(this.setting);
         }
      }

      public boolean isDragging() {
         return this.dragging;
      }

      public void setFromMouse(int mouseX) {
         this.setting.setFraction((double)(mouseX - (this.f_99054304 + 4)) / (this.f_64784750 - 8));
         this.refresh();
      }

      @Override
      public int m_12559000(boolean mouseOver) {
         return 0;
      }

      @Override
      protected void m_77395853(Minecraft mc, int mouseX, int mouseY) {
         if (this.f_59331544) {
            if (this.dragging) {
               this.setFromMouse(mouseX);
            }

            this.refresh();
            mc.m_65924382().m_69671809(f_57413165);
            float light = this.f_89460239 ? 1.0F : 0.5F;
            C_37925375.m_64365553(light, light, light, 1.0F);
            int knob = this.f_99054304 + (int)(this.setting.getFraction() * (this.f_64784750 - 8));
            this.m_66359748(knob, this.f_24716782, 0, 66, 4, 20);
            this.m_66359748(knob + 4, this.f_24716782, 196, 66, 4, 20);
         }
      }

      @Override
      public boolean m_07260289(Minecraft mc, int mouseX, int mouseY) {
         if (!super.m_07260289(mc, mouseX, mouseY)) {
            return false;
         } else {
            this.setFromMouse(mouseX);
            this.dragging = true;
            return true;
         }
      }

      @Override
      public void m_77579459(int mouseX, int mouseY) {
         this.dragging = false;
      }
   }
}
