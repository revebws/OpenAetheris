package dev.aetheris.mc189.hud;

import dev.aetheris.hud.HudCanvas;
import dev.aetheris.mc189.gui.Draw;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_14999373;
import net.minecraft.unmapped.C_23014920;

public final class McHudCanvas implements HudCanvas {
   private C_23014920 font;
   private WorldRenderer batch;

   public void setFont(C_23014920 font) {
      this.font = font;
   }

   void drop() {
      this.batch = null;
   }

   public static void restore() {
      WorldRenderer buffer = Tessellator.getInstance().getWorldRenderer();

      try {
         buffer.finishDrawing();
         buffer.reset();
      } catch (IllegalStateException var2) {
      }

      C_14999373.m_94129982();
      GlStateManager.disableRescaleNormal();
      GlStateManager.enableTexture2D();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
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
         this.batch.pos(x0, y1, 0.0).color(r, g, b, a).endVertex();
         this.batch.pos(x1, y1, 0.0).color(r, g, b, a).endVertex();
         this.batch.pos(x1, y0, 0.0).color(r, g, b, a).endVertex();
         this.batch.pos(x0, y0, 0.0).color(r, g, b, a).endVertex();
      }
   }

   @Override
   public void beginRects() {
      GlStateManager.enableBlend();
      GlStateManager.disableTexture2D();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      this.batch = Tessellator.getInstance().getWorldRenderer();
      this.batch.begin(7, DefaultVertexFormats.POSITION_COLOR);
   }

   @Override
   public void endRects() {
      this.batch = null;
      Tessellator.getInstance().draw();
      GlStateManager.enableTexture2D();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   @Override
   public void drawText(String text, float x, float y, int argb, boolean shadow) {
      this.font.drawString(text, x, y, argb, shadow);
   }
}
