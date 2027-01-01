package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.SliderSetting;
import net.minecraft.unmapped.C_06774341;
import net.minecraft.unmapped.C_37925375;

public final class ItemPhysics extends Module {
   public final SliderSetting tumble = this.add(new SliderSetting("tumble", "Tumble speed", 100.0, 0.0, 200.0, 10.0).suffix("%"))
      .describe("How fast items turn over while they fall. 0% keeps them level.");

   public ItemPhysics() {
      super("itemphysics", "Item Physics", "Dropped items lie on the ground instead of floating and spinning.", Category.VISUAL, false);
   }

   public void transform(C_06774341 item, double x, double y, double z, float partialTicks, boolean block, float scaleY, float moveX, float moveY, float moveZ) {
      float yaw = item.f_66400805 * (float) (180.0 / Math.PI);
      float spin = item.f_47825615 ? 0.0F : (item.m_53005721() + partialTicks) * 18.0F * this.tumble.getFloat() / 100.0F;
      if (block) {
         C_37925375.m_36201038((float)x, (float)y + 0.125F * scaleY, (float)z);
         C_37925375.m_51248307(yaw, 0.0F, 1.0F, 0.0F);
         if (spin != 0.0F) {
            C_37925375.m_51248307(spin, 1.0F, 0.0F, 1.0F);
         }

         C_37925375.m_36201038(-0.5F * moveX, -0.5F * moveY, -0.5F * moveZ);
      } else {
         C_37925375.m_36201038((float)x, (float)y + 0.02F, (float)z);
         C_37925375.m_51248307(yaw, 0.0F, 1.0F, 0.0F);
         C_37925375.m_51248307(-90.0F + spin, 1.0F, 0.0F, 0.0F);
         C_37925375.m_36201038(-moveX, -moveY, -moveZ);
      }

      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }
}
