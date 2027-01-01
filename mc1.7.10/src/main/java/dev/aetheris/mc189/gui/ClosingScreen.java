package dev.aetheris.mc189.gui;

import dev.aetheris.mc189.gui.gfx.Paint;

public final class ClosingScreen extends ScaledScreen {
   @Override
   public boolean m_94022149() {
      return false;
   }

   @Override
   protected void m_29116903(char c, int key) {
   }

   @Override
   protected void render(int mouseX, int mouseY, float partialTicks) {
      if (this.f_78495264.f_26407825 == null) {
         Panorama.draw(this.f_78495264, mouseX, mouseY, partialTicks, this.f_05230747, this.f_07021018, -1207367154);
      }

      Paint p = Paint.get();
      p.begin(this.uiScale);
      if (this.f_78495264.f_26407825 != null) {
         p.rect(0.0F, 0.0F, this.f_05230747, this.f_07021018, Backdrop.colour(-1610349305));
      }

      p.textCentre("Finishing the video...", this.f_05230747 / 2.0F, this.f_07021018 / 2.0F - 12.0F, 18.0F, 1, -1512463);
      p.textCentre(
         "The game closes when it is saved. Close the game again to quit without the video.",
         this.f_05230747 / 2.0F,
         this.f_07021018 / 2.0F + 14.0F,
         11.5F,
         0,
         -6511694
      );
      p.flush();
      Draw.endOverlay();
   }
}
