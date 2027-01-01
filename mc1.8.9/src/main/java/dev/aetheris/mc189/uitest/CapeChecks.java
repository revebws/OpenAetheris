package dev.aetheris.mc189.uitest;

import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.AetherisScreen;
import dev.aetheris.module.CapeDesign;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_85589673;

final class CapeChecks {
   private final UiTestController t;
   private final Minecraft mc = Minecraft.m_20213497();

   CapeChecks(UiTestController t) {
      this.t = t;
   }

   void build() {
      this.t.steps.add(() -> {
         this.mc.m_52715402(null);
         Features.CAPE.resetSettings();
         Features.CAPE.setEnabled(false);
         this.mc.f_58088711.f_33865429 = 1;
         this.t.check("Cape: off, the own player has its own", Features.CAPE.on(this.mc.f_28396371) == null, "");
         this.t.shotAfter("uitest-125-cape-off.png", 6);
      });
      this.wear("bundled", CapeDesign.PROGRESS_PRIDE);
      this.t.steps.add(() -> this.t.check("Cape: only the own player", Features.CAPE.on(null) == null, ""));
      this.wear("from-the-net", CapeDesign.MINECON_2011);
      this.t.steps.add(() -> {
         this.mc.m_52715402(new C_85589673(this.mc.f_28396371));
         this.t.shotAfter("uitest-125-cape-inventory.png", 6);
      });
      this.t.steps.add(() -> {
         this.mc.f_58088711.f_33865429 = 0;
         AetherisScreen screen = new AetherisScreen(null);
         this.mc.m_52715402(screen);
         screen.openModule(Features.CAPE);
         this.t.shotAfter("uitest-125-cape-page.png", 30);
      });
      this.t.steps.add(() -> {
         this.mc.m_52715402(null);
         Features.CAPE.resetSettings();
         Features.CAPE.setEnabled(false);
      });
   }

   private void wear(String name, CapeDesign design) {
      long[] until = new long[1];
      this.t.steps.add(() -> {
         Features.CAPE.setEnabled(true);
         Features.CAPE.design.set(design);
         until[0] = System.nanoTime() + 25000000000L;
      });
      this.t.steps.add(() -> {
         if (Features.CAPE.picture() == null && System.nanoTime() < until[0]) {
            this.t.again();
            this.t.waitMillis(50L);
         }
      });
      this.t.steps.add(() -> {
         C_22168528 on = Features.CAPE.on(this.mc.f_28396371);
         this.t.check("Cape: " + name + " is there", on != null && this.mc.m_65924382().m_17123242(on) != null, String.valueOf(on));
         this.t.shotAfter("uitest-125-cape-" + name + ".png", 6);
      });
   }
}
