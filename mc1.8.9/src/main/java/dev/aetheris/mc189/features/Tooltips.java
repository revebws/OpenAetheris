package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.module.EnchantmentTexts;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_88708284;

public final class Tooltips extends Module {
   private static final int FRAME = 4;
   private static final int LINE = 10;
   private static final long GONE_NANOS = 250000000L;
   public final BooleanSetting scroll = this.add(new BooleanSetting("scroll", "Scroll long tooltips", true))
      .describe("The wheel moves a tooltip that does not fit on the screen. Hold Shift to move it sideways.");
   public final SliderSetting speed = this.add(
         new SliderSetting("speed", "Scroll speed", 3.0, 1.0, 10.0, 1.0).valueText(v -> v == 1.0 ? "1 line" : (int)v + " lines")
      )
      .visibleWhen(this.scroll::get);
   public final BooleanSetting smooth = this.add(new BooleanSetting("smooth", "Smooth scrolling", true)).visibleWhen(this.scroll::get);
   public final BooleanSetting durability = this.add(new BooleanSetting("durability", "Durability numbers", false))
      .describe("Adds a line with the uses an item has left, like 1204 / 1561.");
   public final EnumSetting<EnchantmentTexts.Where> enchantments = this.add(
         new EnumSetting<>("enchantments", "Explain enchantments", EnchantmentTexts.Where.OFF)
      )
      .describe("Says in a line what an enchantment does.");
   public final BooleanSetting maps = this.add(new BooleanSetting("maps", "Show maps", false)).describe("Shows the picture of a filled map in its tooltip.");
   private final EnchantmentLines explained = new EnchantmentLines();
   private final MapTooltip map = new MapTooltip();
   private String title;
   private long lastNanos;
   private int rangeX;
   private int rangeY;
   private float targetX;
   private float targetY;
   private float shownX;
   private float shownY;
   private boolean searching;
   private int left;
   private int top;
   private float offsetX;
   private float offsetY;

   public Tooltips() {
      super("tooltips", "Tooltips", "Scroll long tooltips and keep them on screen. Can also explain enchantments and show maps.", Category.VISUAL, false);
   }

   public boolean place(List<String> lines, int x, int y, int width, int height, C_23014920 font) {
      int textW = 0;
      int i = 0;

      for (int n = lines.size(); i < n; i++) {
         textW = Math.max(textW, font.m_09235706(lines.get(i)));
      }

      i = lines.size() > 1 ? 10 + (lines.size() - 1) * 10 : 8;
      return this.place(lines.get(0), textW, i, x, y, width, height, System.nanoTime());
   }

   boolean place(String first, int textW, int textH, int x, int y, int width, int height, long now) {
      this.left = x + 12;
      if (this.left + textW > width) {
         this.left -= 28 + textW;
      }

      this.top = y - 12;
      if (this.top + textH + 6 > height) {
         this.top = height - textH - 6;
      }

      float dt = Math.min(0.1F, (float)(now - this.lastNanos) / 1.0E9F);
      if (now - this.lastNanos > 250000000L || !first.equals(this.title)) {
         this.targetX = this.targetY = this.shownX = this.shownY = 0.0F;
      }

      this.title = first;
      this.lastNanos = now;
      int boxW = textW + 8;
      int boxH = textH + 8;
      this.rangeX = Math.max(0, boxW - width);
      this.rangeY = Math.max(0, boxH - height);
      this.targetX = Math.min(this.targetX, (float)this.rangeX);
      this.targetY = Math.min(this.targetY, (float)this.rangeY);
      this.shownX = this.approach(this.shownX, this.targetX, dt);
      this.shownY = this.approach(this.shownY, this.targetY, dt);
      float atX = this.rangeX > 0 ? 4.0F - this.shownX : Math.max(4, Math.min(width - 4 - textW, this.left));
      float atY = this.rangeY > 0 ? 4.0F - this.shownY : Math.max(4, Math.min(height - 4 - textH, this.top));
      this.offsetX = atX - this.left;
      this.offsetY = atY - this.top;
      return this.offsetX != 0.0F || this.offsetY != 0.0F;
   }

   private float approach(float value, float target, float dt) {
      return this.smooth.get() && !(Math.abs(target - value) < 0.25F) ? value + (target - value) * (float)(1.0 - Math.exp(-dt * 22.0)) : target;
   }

   public float offsetX() {
      return this.offsetX;
   }

   public float offsetY() {
      return this.offsetY;
   }

   public float scrolledX() {
      return this.targetX;
   }

   public float scrolledY() {
      return this.targetY;
   }

   public boolean wheel(int delta, boolean sideways) {
      if (this.isEnabled() && this.scroll.get() && delta != 0 && (this.rangeX != 0 || this.rangeY != 0) && System.nanoTime() - this.lastNanos <= 250000000L) {
         float step = (delta > 0 ? -1 : 1) * this.speed.getInt() * 10;
         if (this.rangeX <= 0 || !sideways && this.rangeY != 0) {
            this.targetY = Math.max(0.0F, Math.min((float)this.rangeY, this.targetY + step));
         } else {
            this.targetX = Math.max(0.0F, Math.min((float)this.rangeX, this.targetX + step));
         }

         return true;
      } else {
         return false;
      }
   }

   public String durabilityLine(C_88708284 stack, boolean advanced) {
      return !this.searching && this.isEnabled() && this.durability.get() && stack.m_47232453() && (!advanced || !stack.m_39273794())
         ? "Durability: " + (stack.m_74550539() - stack.m_30227787()) + " / " + stack.m_74550539()
         : null;
   }

   public void add(C_88708284 stack, boolean advanced, List<String> lines) {
      if (!this.searching && this.isEnabled()) {
         Minecraft mc = Minecraft.m_20213497();
         if (this.enchantments.get().on(EnchantmentLines.book(stack))) {
            this.explained.add(stack, lines, mc.f_21497584::m_09235706, System.nanoTime());
         }

         String uses = this.durabilityLine(stack, advanced);
         if (uses != null) {
            lines.add(uses);
         }
      }
   }

   public void addMap(C_88708284 stack, List<String> lines) {
      if (!this.searching && this.isEnabled() && this.maps.get()) {
         this.map.add(Minecraft.m_20213497(), stack, lines, 10);
      }
   }

   public void drawn(List<String> lines) {
      this.map.draw(Minecraft.m_20213497(), lines, this.left, this.top, 10);
   }

   public int mapsDrawn() {
      return this.map.drawn();
   }

   public boolean isSearching() {
      return this.searching;
   }

   public boolean beginSearch() {
      if (this.searching) {
         return false;
      } else {
         this.searching = true;
         return true;
      }
   }

   public void endSearch() {
      this.searching = false;
   }

   @Override
   protected void onDisable() {
      this.title = null;
      this.rangeX = this.rangeY = 0;
      this.explained.forget();
      this.map.forget();
   }
}
