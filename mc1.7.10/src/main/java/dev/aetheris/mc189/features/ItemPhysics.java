package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.SliderSetting;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_06774341;

public final class ItemPhysics extends Module {
   public final SliderSetting tumble = this.add(new SliderSetting("tumble", "Tumble speed", 100.0, 0.0, 200.0, 10.0).suffix("%"))
      .describe("How fast items turn over while they fall. 0% keeps them level.");

   public ItemPhysics() {
      super("itemphysics", "Item Physics", "Dropped items lie on the ground instead of floating and spinning.", Category.VISUAL, false);
   }

   public void transform(C_06774341 item, double x, double y, double z, float partialTicks, boolean block, float scaleY, float moveX, float moveY, float moveZ) {
      float yaw = item.f_66400805 * (float) (180.0 / Math.PI);
      float spin = item.f_47825615 ? 0.0F : (item.getAge() + partialTicks) * 18.0F * this.tumble.getFloat() / 100.0F;
      if (block) {
         GlStateManager.translate((float)x, (float)y + 0.125F * scaleY, (float)z);
         GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
         if (spin != 0.0F) {
            GlStateManager.rotate(spin, 1.0F, 0.0F, 1.0F);
         }

         GlStateManager.translate(-0.5F * moveX, -0.5F * moveY, -0.5F * moveZ);
      } else {
         GlStateManager.translate((float)x, (float)y + 0.02F, (float)z);
         GlStateManager.rotate(yaw, 0.0F, 1.0F, 0.0F);
         GlStateManager.rotate(-90.0F + spin, 1.0F, 0.0F, 0.0F);
         GlStateManager.translate(-moveX, -moveY, -moveZ);
      }

      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
