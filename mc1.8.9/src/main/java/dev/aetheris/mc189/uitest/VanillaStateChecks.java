package dev.aetheris.mc189.uitest;

import dev.aetheris.core.Module;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.features.Features;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

final class VanillaStateChecks {
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();
   private float pitch;

   VanillaStateChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t.steps.add(() -> {
         this.pitch = this.mc.f_28396371.f_03549461;
         this.mc.m_52715402(null);
         this.mc.f_58088711.f_63869242 = true;
         this.t.waitFrames(3);
      });
      this.t
         .steps
         .add(
            () -> {
               boolean left = ArcFrame.full()
                  ? CompatGl.anyTestOrBlend() || CompatGl.lighting()
                  : GL11.glIsEnabled(3042) || GL11.glIsEnabled(3008) || GL11.glIsEnabled(2929) || GL11.glIsEnabled(2896);
               this.t.check("a frame ends without blending, tests and lights, as after vanilla's copy of it", !left, "left on: " + left);
               this.mc.f_58088711.f_63869242 = false;
               this.mc.f_58088711.f_33865429 = 1;
               this.look(-90.0F);
               this.t.waitTicks(3);
            }
         );
      this.lineWidth("Hitboxes", Features.HITBOXES, Features.HITBOXES.width);
      this.lineWidth("Chunk Borders", Features.CHUNK_BORDERS, Features.CHUNK_BORDERS.width);
      this.t.steps.add(() -> {
         this.mc.f_58088711.f_33865429 = 0;
         this.look(90.0F);
         this.t.waitTicks(3);
      });
      this.lineWidth("Block Overlay", Features.BLOCK_OVERLAY, Features.BLOCK_OVERLAY.width);
      this.t.steps.add(() -> {
         this.look(this.pitch);
         this.t.waitTicks(2);
      });
   }

   private void look(float to) {
      this.mc.f_28396371.f_03549461 = this.mc.f_28396371.f_45219594 = to;
   }

   private void lineWidth(String name, Module module, SliderSetting width) {
      boolean before = module.isEnabled();
      this.t.steps.add(() -> {
         width.set(5.0);
         module.setEnabled(true);
         this.t.waitTicks(3);
      });
      this.t.steps.add(() -> {
         float left = ArcFrame.full() ? CompatGl.lineWidth() : GL11.glGetFloat(2849);
         this.t.check(name + ": fishing lines and leashes keep vanilla's width", left == 2.0F, "width " + left);
         width.reset();
         module.setEnabled(before);
         this.t.waitTicks(2);
      });
   }
}
