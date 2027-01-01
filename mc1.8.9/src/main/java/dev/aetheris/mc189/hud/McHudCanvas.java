package dev.aetheris.mc189.hud;

import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.gui.Draw;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_90362304;
import net.minecraft.unmapped.C_93396801;
import net.minecraft.unmapped.C_96603444;

public final class McHudCanvas implements HudCanvas {
   private C_23014920 font;
   private C_93396801 batch;

   public void setFont(C_23014920 font) {
      this.font = font;
   }

   void drop() {
      this.batch = null;
   }

   public static void restore() {
      C_93396801 buffer = C_96603444.m_23865043().m_74061400();

      try {
         buffer.m_21091689();
         buffer.m_69412163();
      } catch (IllegalStateException var2) {
      }

      C_14999373.m_94129982();
      C_37925375.m_73776498();
      C_37925375.m_33736929();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public int textWidth(String text) {
      return this.font.m_09235706(text);
   }

   @Override
   public int fontHeight() {
      return this.font.f_30706543;
   }

   @Override
   public void fillRect(float x0, float y0, float x1, float y1, int argb) {
      if (this.batch == null) {
         Draw.rect(x0, y0, x1, y1, argb);
      } else {
         int a = argb >>> 24;
         int r = argb >> 16 & 0xFF;
         int g = argb >> 8 & 0xFF;
         int b = argb & 0xFF;
         this.batch.m_07150154(x0, y1, 0.0).m_78017585(r, g, b, a).m_27858740();
         this.batch.m_07150154(x1, y1, 0.0).m_78017585(r, g, b, a).m_27858740();
         this.batch.m_07150154(x1, y0, 0.0).m_78017585(r, g, b, a).m_27858740();
         this.batch.m_07150154(x0, y0, 0.0).m_78017585(r, g, b, a).m_27858740();
      }
   }

   @Override
   public void beginRects() {
      C_37925375.m_94088189();
      C_37925375.m_52015173();
      C_37925375.m_55656894(770, 771, 1, 0);
      this.batch = C_96603444.m_23865043().m_74061400();
      this.batch.m_90389466(7, C_90362304.f_58409821);
   }

   @Override
   public void endRects() {
      this.batch = null;
      C_96603444.m_23865043().m_70070273();
      C_37925375.m_33736929();
      C_37925375.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void drawText(String text, float x, float y, int argb, boolean shadow) {
      this.font.m_11445413(text, x, y, argb, shadow);
   }
}
