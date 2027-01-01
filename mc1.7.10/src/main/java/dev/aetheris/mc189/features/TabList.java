package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.AetherisClient;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_73166169;
import net.minecraft.unmapped.C_88014908;
import net.minecraft.unmapped.C_97147141;
import net.minecraft.unmapped.C_97595263;

public final class TabList extends Module {
   private static final int ROWS = 20;
   private static final int LINE = 9;
   private static final int TOP = 10;
   public final BooleanSetting pingNumbers = this.add(new BooleanSetting("pingNumbers", "Ping as a number", true))
      .describe("Shows each player's ping in milliseconds, colored from green to red. Shows bars where the numbers do not fit.");
   public final BooleanSetting highlightSelf = this.add(new BooleanSetting("highlightSelf", "Highlight your row", false))
      .describe("Colors the background of your own name.");
   public final ColorSetting highlightColor = this.add(new ColorSetting("highlightColor", "Highlight color", -2140373505, true))
      .fixed()
      .visibleWhen(this.highlightSelf::get);
   public final BooleanSetting selfFirst = this.add(new BooleanSetting("selfFirst", "Your name first", false))
      .describe("Puts you at the top of the list. The others keep the server's order.");
   public final SliderSetting size = this.add(new SliderSetting("size", "Size", 100.0, 50.0, 150.0, 5.0).suffix("%"))
      .describe("Size of the whole list. It gets smaller by itself where it would not fit on the screen.");
   public final SliderSetting opacity = this.add(new SliderSetting("opacity", "Background opacity", 100.0, 0.0, 200.0, 10.0).suffix("%"))
      .describe("100% is vanilla's.");
   private boolean scaled;
   private float scale = 1.0F;
   private float middle;
   private boolean numbers;
   private int ownRow = -1;
   private int row;
   private float right;
   private float bottom;

   public TabList() {
      super("tablist", "Tab List", "Ping in milliseconds and a lighter list.", Category.VISUAL, false);
   }

   public void begin(Minecraft mc) {
      this.row = 0;
      this.ownRow = -1;
      this.scaled = false;
      this.scale = 1.0F;
      this.numbers = false;
      if (this.isEnabled()) {
         C_88014908 handler = mc.f_28396371.f_64157656;
         int places = handler.f_62844422;
         int columns = columns(places);
         int column = Math.min(300 / columns, 150);
         this.numbers = this.pingNumbers.get() && mc.f_26407825.m_63054104().m_63794212(0) == null && numbersFit(mc, handler.f_24920504, places, column);
         ScaledResolution screen = AetherisClient.hud().resolution(mc);
         this.scale = fit(this.size.getFloat() / 100.0F, columns * column, (places + columns - 1) / columns, screen.m_39119333(), screen.m_16103615());
         this.middle = screen.m_39119333() / 2.0F;
         if (this.scale != 1.0F) {
            this.scaled = true;
            GlStateManager.pushMatrix();
            GlStateManager.translate(this.middle * (1.0F - this.scale), 0.0F, 0.0F);
            GlStateManager.scale(this.scale, this.scale, 1.0F);
         }
      }
   }

   public void end() {
      if (this.scaled) {
         this.scaled = false;
         GlStateManager.popMatrix();
      }
   }

   static int columns(int places) {
      int columns = 1;

      while ((places + columns - 1) / columns > 20) {
         columns++;
      }

      return columns;
   }

   static float fit(float chosen, int listWidth, int rows, int width, int height) {
      return Math.min(chosen, Math.min((float)width / (listWidth + 2), (float)height / (10 + rows * 9 + 2)));
   }

   private static boolean numbersFit(Minecraft mc, List<C_97147141> list, int places, int column) {
      C_23014920 font = mc.f_21497584;
      C_73166169 board = mc.f_26407825.m_63054104();
      int name = 0;
      int ping = 0;

      for (int i = 0; i < Math.min(places, list.size()); i++) {
         C_97147141 info = list.get(i);
         ping = Math.max(ping, info.getResponseTime());
         String row = Features.USER_LOGO.row(info, C_97595263.m_12027240(board.m_42132668(info.f_06327086), info.f_06327086));
         name = Math.max(name, font.m_09235706(row));
      }

      return name + font.m_09235706(Integer.toString(ping)) + 5 <= column;
   }

   public boolean numbers() {
      return this.numbers;
   }

   public List<C_97147141> arrange(List<C_97147141> list) {
      Minecraft mc = Minecraft.m_20213497();
      if (this.isEnabled() && (this.highlightSelf.get() || this.selfFirst.get()) && mc.f_28396371 != null) {
         String own = mc.f_28396371.m_98997855();

         for (int i = 0; i < list.size(); i++) {
            if (own.equals(list.get(i).f_06327086)) {
               this.ownRow = !this.highlightSelf.get() ? -1 : (this.selfFirst.get() ? 0 : i);
               if (this.selfFirst.get() && i != 0) {
                  List<C_97147141> arranged = new ArrayList<>(list);
                  arranged.add(0, arranged.remove(i));
                  return arranged;
               }

               return list;
            }
         }

         return list;
      } else {
         return list;
      }
   }

   public int ownRow() {
      return this.ownRow;
   }

   public int rowBackground(int color) {
      return this.row++ == this.ownRow ? this.highlightColor.get() : this.background(color);
   }

   public int background(int color) {
      if (!this.isEnabled()) {
         return color;
      } else {
         int alpha = Math.min(255, Math.round((color >>> 24) * this.opacity.getFloat() / 100.0F));
         return alpha << 24 | color & 16777215;
      }
   }

   public void drew(int right, int bottom) {
      this.right = this.middle + (right - this.middle) * this.scale;
      this.bottom = bottom * this.scale;
   }

   public float drawnScale() {
      return this.scale;
   }

   public float[] end(int unused) {
      return new float[]{this.right, this.bottom};
   }

   public static int pingColor(int ping) {
      if (ping < 0) {
         return -5592406;
      } else if (ping < 50) {
         return -11141291;
      } else if (ping < 100) {
         return -5709729;
      } else if (ping < 150) {
         return -171;
      } else {
         return ping < 300 ? -22016 : -43691;
      }
   }
}
