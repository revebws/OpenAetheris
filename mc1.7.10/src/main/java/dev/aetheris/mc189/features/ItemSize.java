package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.SliderSetting;
import net.minecraft.client.renderer.GlStateManager;

public final class ItemSize extends Module {
   public final SliderSetting size = this.add(new SliderSetting("size", "Size", 100.0, 25.0, 200.0, 5.0).suffix("%"));
   public final SliderSetting x = this.add(new SliderSetting("x", "Left and right", 0.0, -50.0, 50.0, 1.0)).describe("Moves the item sideways.");
   public final SliderSetting y = this.add(new SliderSetting("y", "Up and down", 0.0, -50.0, 50.0, 1.0));
   public final SliderSetting z = this.add(new SliderSetting("z", "Distance", 0.0, -50.0, 50.0, 1.0)).describe("Higher moves the item away from you.");
   public final SliderSetting swingSpeed = this.add(new SliderSetting("swingSpeed", "Swing speed", 100.0, 50.0, 200.0, 10.0).suffix("%"))
      .describe("How fast your own arm swing plays. Haste and Mining Fatigue still change it.");
   public final SliderSetting width = this.add(new SliderSetting("width", "Width", 100.0, 10.0, 300.0, 1.0).suffix("%"))
      .section("Shape")
      .describe("Stretches the item sideways, on top of Size.");
   public final SliderSetting height = this.add(new SliderSetting("height", "Height", 100.0, 10.0, 300.0, 1.0).suffix("%")).section("Shape");
   public final SliderSetting depth = this.add(new SliderSetting("depth", "Depth", 100.0, 10.0, 300.0, 1.0).suffix("%"))
      .section("Shape")
      .describe("Makes flat items thicker or thinner.");
   public final BooleanSetting leftHand = this.add(new BooleanSetting("leftHand", "Left hand", false))
      .section("Hand")
      .describe("Shows your item and arm on the left. Maps stay in the middle.");
   public final BooleanSetting bucket = this.add(new BooleanSetting("bucket", "Steady buckets", false))
      .section("Hand")
      .describe("A bucket does not dip out of view when you fill or empty it.");

   public ItemSize() {
      super("itemsize", "Item Size", "Change the position, size and hand of the item you hold, and the swing speed.", Category.VISUAL, false);
   }

   public boolean leftHanded(boolean map) {
      return this.isEnabled() && this.leftHand.get() && !map;
   }

   public void place() {
      if (this.isEnabled() && (this.x.get() != 0.0 || this.y.get() != 0.0 || this.z.get() != 0.0)) {
         GlStateManager.translate(this.x.getFloat() * 0.01F, this.y.getFloat() * 0.01F, -this.z.getFloat() * 0.01F);
      }
   }

   public void scale() {
      if (this.isEnabled() && (this.size.get() != 100.0 || this.width.get() != 100.0 || this.height.get() != 100.0 || this.depth.get() != 100.0)) {
         float s = this.size.getFloat() / 100.0F;
         GlStateManager.scale(s * this.width.getFloat() / 100.0F, s * this.height.getFloat() / 100.0F, s * this.depth.getFloat() / 100.0F);
      }
   }

   public int swingTicks(int vanilla) {
      return this.isEnabled() && this.swingSpeed.get() != 100.0 ? Math.max(1, Math.round(vanilla * 100.0F / this.swingSpeed.getFloat())) : vanilla;
   }
}
