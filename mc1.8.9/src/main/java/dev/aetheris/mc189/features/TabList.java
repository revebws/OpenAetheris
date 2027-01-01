package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import java.util.List;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_95231345;
import net.minecraft.unmapped.C_97147141;

public final class TabList extends Module {
   private static final int BARS = 13;
   private static final int NUMBER_EXTRA = 8;
   public final BooleanSetting pingNumbers = this.add(new BooleanSetting("pingNumbers", "Ping as a number", true))
      .describe("Shows each player's ping in milliseconds, colored from green to red. Shows bars where the numbers do not fit.");
   public final BooleanSetting header = this.add(new BooleanSetting("header", "Show header and footer", true))
      .describe("The server's text above and below the list.");
   public final BooleanSetting highlightSelf = this.add(new BooleanSetting("highlightSelf", "Highlight your row", false))
      .describe("Colors the background of your own name.");
   public final ColorSetting highlightColor = this.add(new ColorSetting("highlightColor", "Highlight color", -2140373505, true))
      .fixed()
      .visibleWhen(this.highlightSelf::get);
   public final BooleanSetting selfFirst = this.add(new BooleanSetting("selfFirst", "Your name first", false))
      .describe("Puts you at the top of the list, above the teams. The others keep the server's order.");
   public final BooleanSetting heads = this.add(new BooleanSetting("heads", "Player heads", true))
      .describe("The faces next to the names. Vanilla shows them on servers that check accounts.");
   public final SliderSetting size = this.add(new SliderSetting("size", "Size", 100.0, 50.0, 150.0, 5.0).suffix("%"))
      .describe("Size of the whole list. A smaller one has room for longer names. It gets smaller by itself where it would not fit on the screen.");
   public final SliderSetting opacity = this.add(new SliderSetting("opacity", "Background opacity", 100.0, 0.0, 200.0, 10.0).suffix("%"))
      .describe("100% is vanilla's.");
   private static final int MOST = 80;
   private static final int ROWS = 20;
   private static final int LINE = 9;
   private int players;
   private C_95231345 above;
   private C_95231345 below;
   private int textRoom;
   private int textHeight;
   private float scale = 1.0F;
   private int longestPing;
   private int number;
   private int extra;
   private boolean bars;
   private int names;
   private float right;
   private float bottom;
   private int ownRow = -1;
   private int row;

   public TabList() {
      super("tablist", "Tab List", "Ping in milliseconds and a lighter list.", Category.VISUAL, false);
   }

   public boolean numbers() {
      return this.isEnabled() && this.pingNumbers.get() && !this.bars;
   }

   public int pingColumn(Minecraft mc, int vanilla) {
      this.extra = 0;
      if (this.isEnabled() && this.pingNumbers.get()) {
         this.number = mc.f_21497584.m_09235706(Integer.toString(this.longestPing));
         this.extra = Math.max(8, this.number + 3 - 13);
      }

      return vanilla + this.extra;
   }

   public boolean header() {
      return !this.isEnabled() || this.header.get();
   }

   public boolean heads() {
      return !this.isEnabled() || this.heads.get();
   }

   public float scale(Minecraft mc, int names, int width, C_95231345 header, C_95231345 footer) {
      this.scale = 1.0F;
      this.bars = false;
      this.names = names;
      if (this.isEnabled()) {
         float chosen = this.size.getFloat() / 100.0F;
         int room = Math.round(width / chosen) - 50;
         if (header != this.above || footer != this.below || room != this.textRoom) {
            this.above = header;
            this.below = footer;
            this.textRoom = room;
            this.textHeight = height(mc, header, room) + height(mc, footer, room);
         }

         int high = new C_43718703(mc).m_16103615();
         this.scale = fit(chosen, this.players, names, this.textHeight, width, high);
         int columns = columns(this.players);
         if (this.extra > 0 && !numbersFit(names, columns, this.extra, Math.round(width / this.scale) - 50, this.number)) {
            this.bars = true;
            this.names = names - columns * this.extra;
            this.scale = fit(chosen, this.players, this.names, this.textHeight, width, high);
         }
      }

      return this.scale;
   }

   public int names() {
      return this.names;
   }

   static boolean numbersFit(int names, int columns, int extra, int room, int number) {
      int beforePing = names / columns - 13 - extra;
      return Math.min(names, room) / columns >= beforePing + number + 1;
   }

   private static int columns(int players) {
      int columns = 1;

      while ((players + columns - 1) / columns > 20) {
         columns++;
      }

      return columns;
   }

   private static int height(Minecraft mc, C_95231345 text, int room) {
      return text == null ? 0 : mc.f_21497584.m_99776868(text.m_42269114(), room).size() * 9 + 1;
   }

   static float fit(float chosen, int players, int names, int textHeight, int width, int height) {
      int columns = columns(players);
      int rows = (players + columns - 1) / columns;
      float wide = (float)width / (names + (columns - 1) * 5 + 50);
      float high = (float)height / (10 + rows * 9 + textHeight + 2);
      return Math.min(chosen, Math.min(Math.max(1.0F, wide), high));
   }

   public void drew(int right, int bottom) {
      this.right = right * this.scale;
      this.bottom = bottom * this.scale;
   }

   public float drawnScale() {
      return this.scale;
   }

   public float[] end() {
      return new float[]{this.right, this.bottom};
   }

   public void arrange(List<C_97147141> list) {
      this.ownRow = -1;
      this.row = 0;
      this.players = Math.min(80, list.size());
      this.longestPing = 0;

      for (int i = 0; i < this.players; i++) {
         this.longestPing = Math.max(this.longestPing, list.get(i).m_77971615());
      }

      if (this.isEnabled() && (this.highlightSelf.get() || this.selfFirst.get()) && Minecraft.m_20213497().f_28396371 != null) {
         UUID own = Minecraft.m_20213497().f_28396371.m_90846921();

         for (int i = 0; i < list.size(); i++) {
            if (own.equals(list.get(i).m_15269411().getId())) {
               if (this.selfFirst.get()) {
                  list.add(0, list.remove(i));
               }

               this.ownRow = !this.highlightSelf.get() ? -1 : (this.selfFirst.get() ? 0 : i);
               return;
            }
         }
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
