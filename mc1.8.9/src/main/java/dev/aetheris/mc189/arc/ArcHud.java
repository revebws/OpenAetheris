package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudElement;
import dev.aetheris.hud.HudFaults;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.gui.Draw;
import dev.aetheris.mc189.hud.HudIcons;
import dev.aetheris.mc189.hud.HudRenderer;
import dev.aetheris.mc189.hud.McHudCanvas;
import dev.aetheris.mc189.perf.font.FontGate;
import dev.aetheris.mc189.perf.mixin.arc.ArcFontRendererAccessor;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_23014920;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_43718703;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_65593626;
import net.minecraft.unmapped.C_67935091;
import net.minecraft.unmapped.C_88095733;

public final class ArcHud implements C_65593626 {
   private final Minecraft mc;
   private final ArcRenderer arc;
   private final boolean glFrame;
   private final ArcHud.Canvas canvas = new ArcHud.Canvas();
   private int atlas;
   private int atlasGlName;
   private int[] charWidth;
   private long fallbacks;
   private float guiW;
   private float guiH;
   private boolean passOpen;

   ArcHud(Minecraft mc, ArcRenderer arc) {
      this(mc, arc, true);
   }

   ArcHud(Minecraft mc, ArcRenderer arc, boolean glFrame) {
      this.mc = mc;
      this.arc = arc;
      this.glFrame = glFrame;
      ((C_67935091)mc.m_11332062()).m_53526000(this);
      if (this.atlas <= 0) {
         throw new IllegalStateException("font atlas could not be created");
      }
   }

   @Override
   public void m_94505059(C_52500310 manager) {
      C_23014920 font = this.mc.f_21497584;
      ArcFontRendererAccessor acc = (ArcFontRendererAccessor)font;
      this.charWidth = acc.aetheris$arcCharWidth();
      C_22168528 loc = acc.aetheris$arcFontTexture();

      try (InputStream in = manager.m_47960211(loc).m_96038928()) {
         BufferedImage img = C_88095733.m_44042584(in);
         int w = img.getWidth();
         int h = img.getHeight();
         int[] argb = img.getRGB(0, 0, w, h, null, 0, w);
         if (this.atlas <= 0) {
            this.atlas = this.arc.createTexture(w, h, argb, false, false);
         } else {
            this.arc.updateTexture(this.atlas, w, h, argb);
         }

         this.atlasGlName = this.arc.textureGlName(this.atlas);
         AetherisClient.LOGGER.info("[arc] glyph atlas {} ({}x{}) -> texture {} (GL {})", loc, w, h, this.atlas, this.atlasGlName);
      } catch (Exception var12) {
         AetherisClient.LOGGER.warn("[arc] could not load the glyph atlas {}: {}", loc, var12.toString());
      }
   }

   long fallbacks() {
      return this.fallbacks;
   }

   void resetFallbacks() {
      this.fallbacks = 0L;
   }

   public void render(List<HudModule> modules, C_43718703 sr) {
      this.render(modules, sr, null);
   }

   void render(List<HudModule> modules, C_43718703 sr, List<String> lines) {
      this.render(modules, sr, lines, false);
   }

   void render(List<HudModule> modules, C_43718703 sr, List<String> lines, boolean bottom) {
      long t0 = this.glFrame && ArcBridge.timing() ? System.nanoTime() : 0L;
      float sw = sr.m_39119333();
      float sh = sr.m_16103615();
      this.guiW = (float)sr.m_31221441();
      this.guiH = (float)sr.m_98453558();
      this.canvas.font = this.mc.f_21497584;
      this.openPass();
      int i = 0;

      for (int n = modules.size(); i < n; i++) {
         HudModule m = modules.get(i);
         if (m.isHudEnabled()) {
            this.draw(m, sw, sh);
         }
      }

      if (lines != null) {
         this.canvas.tx = 0.0F;
         this.canvas.ty = 0.0F;
         this.canvas.s = 1.0F;
         float y0 = bottom ? this.guiH - 2.0F - 10.0F * lines.size() : 2.0F;
         int ix = 0;

         for (int nx = lines.size(); ix < nx; ix++) {
            this.canvas.drawText(lines.get(ix), 2.0F, y0 + 10.0F * ix, -1, true);
         }
      }

      this.closePass();
      if (t0 != 0L) {
         ArcBridge.addJavaNs(System.nanoTime() - t0);
      }
   }

   private void draw(HudModule m, float sw, float sh) {
      if (HudFaults.isOut(m)) {
         this.canvas.tx = 0.0F;
         this.canvas.ty = 0.0F;
         this.canvas.s = 1.0F;
         HudRenderer.note(m, this.canvas, sw, sh);
      } else {
         try {
            m.update(this.canvas);
            HudElement e = m.getElement();
            this.canvas.tx = e.left(sw);
            this.canvas.ty = e.top(sh);
            this.canvas.s = e.getScale();
            m.draw(this.canvas);
         } catch (LinkageError | RuntimeException var5) {
            HudRenderer.failed(m, var5);
         }
      }
   }

   private void openPass() {
      this.passOpen = this.arc.uiBegin(this.guiW, this.guiH, this.atlas, this.atlasGlName);
   }

   private void closePass() {
      if (this.passOpen) {
         this.passOpen = false;
         if (!this.glFrame) {
            this.arc.uiEnd();
         } else {
            C_37925375.m_79158255(C_16155876.f_46745136);
            C_37925375.m_94088189();
            C_37925375.m_55656894(770, 771, 1, 0);
            C_37925375.m_20466433(this.atlasGlName);
            this.arc.uiEnd();
         }
      }
   }

   private boolean asciiOnly(String text, C_23014920 font) {
      if (FontGate.OPEN && !font.m_04045367() && !font.m_47211777()) {
         int i = 0;

         for (int n = text.length(); i < n; i++) {
            char c = text.charAt(i);
            if (c < ' ' || c > '~') {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private final class Canvas implements HudCanvas, HudIcons.Bridge {
      C_23014920 font;
      float tx;
      float ty;
      float s = 1.0F;

      @Override
      public void gameDraw(Runnable action) {
         this.vanilla(action);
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
         if (argb >>> 24 != 0 && !(x1 <= x0) && !(y1 <= y0)) {
            if (!ArcHud.this.passOpen) {
               this.vanilla(() -> Draw.rect(x0, y0, x1, y1, argb));
            } else {
               ArcHud.this.arc.uiRect(this.tx + x0 * this.s, this.ty + y0 * this.s, this.tx + x1 * this.s, this.ty + y1 * this.s, argb);
            }
         }
      }

      @Override
      public void drawText(String real, float x, float y, int argb, boolean shadow) {
         String text = Features.NICK_HIDER.apply(real);
         if (ArcHud.this.passOpen && ArcHud.this.asciiOnly(text, this.font)) {
            int color = argb;
            if ((argb & -67108864) == 0) {
               color = argb | 0xFF000000;
            }

            if (shadow) {
               this.glyphs(text, x + 1.0F, y + 1.0F, (color & 16579836) >> 2 | color & 0xFF000000);
            }

            this.glyphs(text, x, y, color);
         } else {
            ArcHud.this.fallbacks++;
            this.vanilla(() -> this.font.m_11445413(text, x, y, argb, shadow));
         }
      }

      private void glyphs(String text, float x, float y, int color) {
         int[] widths = ArcHud.this.charWidth;
         float px = x;
         int i = 0;

         for (int n = text.length(); i < n; i++) {
            char c = text.charAt(i);
            if (c == ' ') {
               px += 4.0F;
            } else {
               int adv = widths[c];
               float f = adv - 0.01F;
               float u = c % 16 * 8;
               float v = c / 16 * 8;
               float qx1 = px + f - 1.0F;
               float qy1 = y + 7.99F;
               ArcHud.this.arc
                  .uiQuad(
                     this.tx + px * this.s,
                     this.ty + y * this.s,
                     this.tx + qx1 * this.s,
                     this.ty + qy1 * this.s,
                     u / 128.0F,
                     v / 128.0F,
                     (u + f - 1.0F) / 128.0F,
                     (v + 7.99F) / 128.0F,
                     color
                  );
               px += adv;
            }
         }
      }

      private void vanilla(Runnable draw) {
         if (ArcHud.this.glFrame) {
            boolean wasOpen = ArcHud.this.passOpen;
            ArcHud.this.closePass();
            C_37925375.m_55305366();
            C_37925375.m_36201038(this.tx, this.ty, 0.0F);
            C_37925375.m_77345436(this.s, this.s, 1.0F);

            try {
               draw.run();
            } catch (LinkageError | RuntimeException var7) {
               McHudCanvas.restore();
               throw var7;
            } finally {
               C_37925375.m_23590488();
               if (wasOpen) {
                  ArcHud.this.openPass();
               }
            }
         }
      }
   }
}
