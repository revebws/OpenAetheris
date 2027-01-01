package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.arc.EntityAbShot;
import dev.aetheris.mc189.replay.Replay;
import dev.aetheris.mc189.replay.ReplayClock;
import net.minecraft.client.Minecraft;

public final class CustomGlint extends Module {
   public static final int VANILLA = -8372020;
   public final ColorSetting color = this.add(new ColorSetting("color", "Color", -8372020, false));
   public final SliderSetting speed = this.add(new SliderSetting("speed", "Speed", 100.0, 0.0, 300.0, 10.0).suffix("%")).describe("0% stops the shimmer.");
   private int shown = -8372020;

   public CustomGlint() {
      super("customglint", "Custom Glint", "Change the color and speed of the enchantment glint.", Category.VISUAL, false);
   }

   public void tick() {
      if (this.isEnabled()) {
         this.shown = this.color.get();
      }
   }

   private int color() {
      return this.color.isRainbow() ? this.shown : this.color.base();
   }

   public int itemColor(int vanilla) {
      return this.isEnabled() ? 0xFF000000 | this.color() & 16777215 : vanilla;
   }

   public float armorChannel(int channel, float vanilla) {
      if (!this.isEnabled()) {
         return vanilla;
      } else {
         int shift = 16 - channel * 8;
         return (this.color() >> shift & 0xFF) / 255.0F * 0.76F;
      }
   }

   public long clock(long time) {
      return this.itemTime(EntityAbShot.glintMillis >= 0L ? EntityAbShot.glintMillis : (Replay.active() ? ReplayClock.millis() : time));
   }

   public long itemTime(long vanilla) {
      return this.isEnabled() && this.speed.get() != 100.0 ? (long)(vanilla * (this.speed.get() / 100.0)) : vanilla;
   }

   public long clock() {
      return this.clock(Minecraft.m_55160953());
   }

   public float armorScroll(float vanilla) {
      return this.isEnabled() ? vanilla * this.speed.getFloat() / 100.0F : vanilla;
   }
}
