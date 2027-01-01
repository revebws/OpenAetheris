package dev.aetheris.mc189.gui.gfx;

import dev.aetheris.mc189.features.Features;
import java.util.Arrays;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

public final class Paint {
   public static final int REGULAR = 0;
   public static final int SEMIBOLD = 1;
   private static Paint shared;
   private final Atlas atlas = new Atlas();
   private final Glyphs glyphs = new Glyphs(this.atlas);
   private final Masks masks = new Masks(this.atlas);
   private float s = 1.0F;
   private float alpha = 1.0F;
   private float ox;
   private float oy;
   private float cx0;
   private float cy0;
   private float cx1;
   private float cy1;
   private final float[] clips = new float[128];
   private int clipDepth;
   private float[] v = new float[16384];
   private int[] c = new int[4096];
   private int quads;

   private Paint() {
   }

   public static Paint get() {
      if (shared == null) {
         shared = new Paint();
      }

      return shared;
   }

   public static void loadFonts() {
      Glyphs.load();
   }

   public void begin(float scale) {
      if (this.quads > 0) {
         this.flush();
      }

      this.atlas.beginFrame();
      this.s = scale;
      this.alpha = 1.0F;
      this.ox = 0.0F;
      this.oy = 0.0F;
      this.clipDepth = 0;
      this.cx0 = this.cy0 = -1.0E9F;
      this.cx1 = this.cy1 = 1.0E9F;
   }

   public int atlasSize() {
      return this.atlas.size();
   }

   public float scale() {
      return this.s;
   }

   public void setAlpha(float a) {
      this.alpha = Math.max(0.0F, Math.min(1.0F, a));
   }

   public float getAlpha() {
      return this.alpha;
   }

   public void setOffset(float x, float y) {
      this.ox = x;
      this.oy = y;
   }

   public float offsetX() {
      return this.ox;
   }

   public float offsetY() {
      return this.oy;
   }

   public void pushClip(float x, float y, float w, float h) {
      int i = this.clipDepth++ * 4;
      this.clips[i] = this.cx0;
      this.clips[i + 1] = this.cy0;
      this.clips[i + 2] = this.cx1;
      this.clips[i + 3] = this.cy1;
      this.cx0 = Math.max(this.cx0, this.snap(x + this.ox));
      this.cy0 = Math.max(this.cy0, this.snap(y + this.oy));
      this.cx1 = Math.min(this.cx1, this.snap(x + w + this.ox));
      this.cy1 = Math.min(this.cy1, this.snap(y + h + this.oy));
   }

   public boolean clipped() {
      return this.clipDepth > 0;
   }

   public float[] clipPixels() {
      return new float[]{this.cx0, this.cy0, this.cx1, this.cy1};
   }

   public void popClip() {
      int i = --this.clipDepth * 4;
      this.cx0 = this.clips[i];
      this.cy0 = this.clips[i + 1];
      this.cx1 = this.clips[i + 2];
      this.cy1 = this.clips[i + 3];
   }

   private float snap(float units) {
      return Math.round(units * this.s);
   }

   public void rect(float x, float y, float w, float h, int argb) {
      if (argb >>> 24 != 0 && !(w <= 0.0F) && !(h <= 0.0F)) {
         float x0 = this.snap(x + this.ox);
         float y0 = this.snap(y + this.oy);
         float x1 = this.snap(x + w + this.ox);
         float y1 = this.snap(y + h + this.oy);
         this.solid(x0, y0, Math.max(x1, x0 + 1.0F), Math.max(y1, y0 + 1.0F), argb);
      }
   }

   public void hline(float x, float y, float w, int argb) {
      float x0 = this.snap(x + this.ox);
      float y0 = this.snap(y + this.oy);
      this.solid(x0, y0, this.snap(x + w + this.ox), y0 + 1.0F, argb);
   }

   public void vline(float x, float y, float h, int argb) {
      float x0 = this.snap(x + this.ox);
      float y0 = this.snap(y + this.oy);
      this.solid(x0, y0, x0 + 1.0F, this.snap(y + h + this.oy), argb);
   }

   public void gradient(float x, float y, float w, float h, int tl, int tr, int bl, int br) {
      this.quad(this.snap(x + this.ox), this.snap(y + this.oy), this.snap(x + w + this.ox), this.snap(y + h + this.oy), 2.0F, 2.0F, 2.0F, 2.0F, tl, tr, bl, br);
   }

   public void round(float x, float y, float w, float h, float r, int argb) {
      if (argb >>> 24 != 0) {
         float x0 = this.snap(x + this.ox);
         float y0 = this.snap(y + this.oy);
         float x1 = this.snap(x + w + this.ox);
         float y1 = this.snap(y + h + this.oy);
         if (!(x1 <= x0) && !(y1 <= y0)) {
            int rr = Math.min(Math.round(r * this.s), (int)Math.min((x1 - x0) / 2.0F, (y1 - y0) / 2.0F));
            int at = rr > 0 ? this.masks.corner(rr) : -1;
            if (at < 0) {
               this.solid(x0, y0, x1, y1, argb);
            } else {
               this.corners(x0, y0, x1, y1, rr, rr, at, argb);
               this.solid(x0 + rr, y0, x1 - rr, y0 + rr, argb);
               this.solid(x0, y0 + rr, x1, y1 - rr, argb);
               this.solid(x0 + rr, y1 - rr, x1 - rr, y1, argb);
            }
         }
      }
   }

   public void stroke(float x, float y, float w, float h, float r, float t, int argb) {
      if (argb >>> 24 != 0) {
         float x0 = this.snap(x + this.ox);
         float y0 = this.snap(y + this.oy);
         float x1 = this.snap(x + w + this.ox);
         float y1 = this.snap(y + h + this.oy);
         if (!(x1 <= x0) && !(y1 <= y0)) {
            int tt = Math.max(1, Math.round(t * this.s));
            int rr = Math.min(Math.round(r * this.s), (int)Math.min((x1 - x0) / 2.0F, (y1 - y0) / 2.0F));
            if (rr < tt) {
               this.solid(x0, y0, x1, y0 + tt, argb);
               this.solid(x0, y1 - tt, x1, y1, argb);
               this.solid(x0, y0 + tt, x0 + tt, y1 - tt, argb);
               this.solid(x1 - tt, y0 + tt, x1, y1 - tt, argb);
            } else {
               int at = this.masks.ring(rr, tt);
               if (at >= 0) {
                  this.corners(x0, y0, x1, y1, rr, rr, at, argb);
                  this.solid(x0 + rr, y0, x1 - rr, y0 + tt, argb);
                  this.solid(x0 + rr, y1 - tt, x1 - rr, y1, argb);
                  this.solid(x0, y0 + rr, x0 + tt, y1 - rr, argb);
                  this.solid(x1 - tt, y0 + rr, x1, y1 - rr, argb);
               }
            }
         }
      }
   }

   public void shadow(float x, float y, float w, float h, float r, float blur, int argb) {
      if (argb >>> 24 != 0) {
         int sigma = Math.max(1, Math.round(blur * this.s / 3.0F));
         int rr = Math.max(0, Math.round(r * this.s));
         int at = this.masks.shadow(rr, sigma);
         if (at >= 0) {
            int m = 3 * sigma;
            int b = rr + 2 * m;
            float x0 = this.snap(x + this.ox) - m;
            float y0 = this.snap(y + this.oy) - m;
            float x1 = this.snap(x + w + this.ox) + m;
            float y1 = this.snap(y + h + this.oy) + m;
            int cw = (int)Math.min((float)b, (x1 - x0) / 2.0F);
            int ch = (int)Math.min((float)b, (y1 - y0) / 2.0F);
            this.corners(x0, y0, x1, y1, cw, ch, at, argb);
            int u = at & 65535;
            int vv = at >>> 16;
            if (x1 - x0 > 2 * b) {
               float col = u + b - 0.5F;
               this.quad(x0 + b, y0, x1 - b, y0 + ch, col, vv, col, vv + ch, argb, argb, argb, argb);
               this.quad(x0 + b, y1 - ch, x1 - b, y1, col, vv + ch, col, vv, argb, argb, argb, argb);
            }

            if (y1 - y0 > 2 * b) {
               float row = vv + b - 0.5F;
               this.quad(x0, y0 + b, x0 + cw, y1 - b, u, row, u + cw, row, argb, argb, argb, argb);
               this.quad(x1 - cw, y0 + b, x1, y1 - b, u + cw, row, u, row, argb, argb, argb, argb);
            }

            if (x1 - x0 > 2 * b && y1 - y0 > 2 * b) {
               this.solid(x0 + b, y0 + b, x1 - b, y1 - b, argb);
            }
         }
      }
   }

   public void circle(float cx, float cy, float radius, int argb) {
      this.round(cx - radius, cy - radius, radius * 2.0F, radius * 2.0F, radius, argb);
   }

   private void corners(float x0, float y0, float x1, float y1, int cw, int ch, int at, int argb) {
      int u = at & 65535;
      int vv = at >>> 16;
      this.quad(x0, y0, x0 + cw, y0 + ch, u, vv, u + cw, vv + ch, argb, argb, argb, argb);
      this.quad(x1 - cw, y0, x1, y0 + ch, u + cw, vv, u, vv + ch, argb, argb, argb, argb);
      this.quad(x0, y1 - ch, x0 + cw, y1, u, vv + ch, u + cw, vv, argb, argb, argb, argb);
      this.quad(x1 - cw, y1 - ch, x1, y1, u + cw, vv + ch, u, vv, argb, argb, argb, argb);
   }

   private void solid(float x0, float y0, float x1, float y1, int argb) {
      this.quad(x0, y0, x1, y1, 2.0F, 2.0F, 2.0F, 2.0F, argb, argb, argb, argb);
   }

   public float width(String text, float size, int weight) {
      return this.widthOf(Features.NICK_HIDER.apply(text), size, weight);
   }

   private float widthOf(String text, float size, int weight) {
      return this.glyphs.face(weight, size * this.s).advance(text) / this.s;
   }

   public String fit(String text, float max, float size, int weight) {
      text = Features.NICK_HIDER.apply(text);
      Glyphs.Face f = this.glyphs.face(weight, size * this.s);
      if (f.fitting(text, max, this.s) == text.length()) {
         return text;
      } else {
         float room = max - this.widthOf("…", size, weight);
         return room <= 0.0F ? "" : text.substring(0, f.fitting(text, room, this.s)).stripTrailing() + "…";
      }
   }

   public float text(String text, float x, float cy, float size, int weight, int argb) {
      text = Features.NICK_HIDER.apply(text);
      Glyphs.Face f = this.glyphs.face(weight, size * this.s);
      float pen = (x + this.ox) * this.s;
      float base = Math.round((cy + this.oy) * this.s + (f.ascent - f.descent) / 2.0F);
      float start = pen;
      int i = 0;

      while (i < text.length()) {
         int cp = text.codePointAt(i);
         i += Character.charCount(cp);
         Glyphs.Glyph g = f.glyph(cp);
         if (g.w > 0 && argb >>> 24 != 0) {
            float gx = Math.round(pen) + g.dx;
            float gy = base + g.dy;
            this.quad(gx, gy, gx + g.w, gy + g.h, g.u, g.v, g.u + g.w, g.v + g.h, argb, argb, argb, argb);
         }

         pen += g.advance;
      }

      return (pen - start) / this.s;
   }

   public float textRight(String text, float right, float cy, float size, int weight, int argb) {
      float w = this.width(text, size, weight);
      this.text(text, right - w, cy, size, weight, argb);
      return w;
   }

   public float textCentre(String text, float cx, float cy, float size, int weight, int argb) {
      float w = this.width(text, size, weight);
      this.text(text, cx - w / 2.0F, cy, size, weight, argb);
      return w;
   }

   public void icon(String name, float cx, float cy, float size, int argb) {
      Glyphs.Glyph g = this.glyphs.icon(name, size * this.s);
      if (g != null && g.w != 0) {
         float x = Math.round((cx + this.ox) * this.s - g.w / 2.0F);
         float y = Math.round((cy + this.oy) * this.s - g.h / 2.0F);
         this.quad(x, y, x + g.w, y + g.h, g.u, g.v, g.u + g.w, g.v + g.h, argb, argb, argb, argb);
      }
   }

   public void pointer(float x, float y, float unit) {
      float px = Math.round((x + this.ox) * this.s);
      float py = Math.round((y + this.oy) * this.s);

      for (int part = 0; part < 2; part++) {
         Glyphs.Glyph g = this.glyphs.pointer(part, unit * this.s);
         if (g != null && g.w != 0) {
            int argb = part == 0 ? -15724528 : -1;
            this.quad(px + g.dx, py + g.dy, px + g.dx + g.w, py + g.dy + g.h, g.u, g.v, g.u + g.w, g.v + g.h, argb, argb, argb, argb);
         }
      }
   }

   public void logo(float x, float y, float size) {
      this.logo(x, y, size, -5983489, -9929729);
   }

   public void logo(float x, float y, float size, int peak, int wing) {
      float px = Math.round((x + this.ox) * this.s);
      float py = Math.round((y + this.oy) * this.s);

      for (int part = 0; part < 2; part++) {
         Glyphs.Glyph g = this.glyphs.logo(part, size * this.s);
         if (g != null && g.w != 0) {
            int argb = part == 0 ? peak : wing;
            float gx = px + g.dx;
            float gy = py + g.dy;
            this.quad(gx, gy, gx + g.w, gy + g.h, g.u, g.v, g.u + g.w, g.v + g.h, argb, argb, argb, argb);
         }
      }
   }

   public void image(int glTexture, float x, float y, float w, float h, float u0, float v0, float u1, float v1, int argb) {
      float x0 = this.snap(x + this.ox);
      float y0 = this.snap(y + this.oy);
      float x1 = this.snap(x + w + this.ox);
      float y1 = this.snap(y + h + this.oy);
      if (!(x1 <= this.cx0) && !(y1 <= this.cy0) && !(x0 >= this.cx1) && !(y0 >= this.cy1) && !(x1 <= x0) && !(y1 <= y0)) {
         float nx0 = Math.max(x0, this.cx0);
         float ny0 = Math.max(y0, this.cy0);
         float nx1 = Math.min(x1, this.cx1);
         float ny1 = Math.min(y1, this.cy1);
         float nu0 = u0 + (u1 - u0) * (nx0 - x0) / (x1 - x0);
         float nu1 = u0 + (u1 - u0) * (nx1 - x0) / (x1 - x0);
         float nv0 = v0 + (v1 - v0) * (ny0 - y0) / (y1 - y0);
         float nv1 = v0 + (v1 - v0) * (ny1 - y0) / (y1 - y0);
         this.flush();
         int col = this.fade(argb);
         float inv = 1.0F / this.s;
         GlStateManager.enableTexture2D();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.disableAlpha();
         GlStateManager.bindTexture(glTexture);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         Tessellator tess = Tessellator.getInstance();
         WorldRenderer wr = tess.getWorldRenderer();
         wr.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
         int r = col >> 16 & 0xFF;
         int g = col >> 8 & 0xFF;
         int b = col & 0xFF;
         int a = col >>> 24;
         wr.pos(nx0 * inv, ny1 * inv, 0.0).tex(nu0, nv1).color(r, g, b, a).endVertex();
         wr.pos(nx1 * inv, ny1 * inv, 0.0).tex(nu1, nv1).color(r, g, b, a).endVertex();
         wr.pos(nx1 * inv, ny0 * inv, 0.0).tex(nu1, nv0).color(r, g, b, a).endVertex();
         wr.pos(nx0 * inv, ny0 * inv, 0.0).tex(nu0, nv0).color(r, g, b, a).endVertex();
         tess.draw();
         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
      }
   }

   private void quad(float x0, float y0, float x1, float y1, float u0, float v0, float u1, float v1, int tl, int tr, int bl, int br) {
      if (!(x1 <= x0) && !(y1 <= y0)) {
         if (x0 < this.cx0 || y0 < this.cy0 || x1 > this.cx1 || y1 > this.cy1) {
            if (x1 <= this.cx0 || y1 <= this.cy0 || x0 >= this.cx1 || y0 >= this.cy1) {
               return;
            }

            float nx0 = Math.max(x0, this.cx0);
            float ny0 = Math.max(y0, this.cy0);
            float nx1 = Math.min(x1, this.cx1);
            float ny1 = Math.min(y1, this.cy1);
            float fx0 = (nx0 - x0) / (x1 - x0);
            float fx1 = (nx1 - x0) / (x1 - x0);
            float fy0 = (ny0 - y0) / (y1 - y0);
            float fy1 = (ny1 - y0) / (y1 - y0);
            int ntl = bilerp(tl, tr, bl, br, fx0, fy0);
            int ntr = bilerp(tl, tr, bl, br, fx1, fy0);
            int nbl = bilerp(tl, tr, bl, br, fx0, fy1);
            int nbr = bilerp(tl, tr, bl, br, fx1, fy1);
            float nu0 = u0 + (u1 - u0) * fx0;
            float nu1 = u0 + (u1 - u0) * fx1;
            float nv0 = v0 + (v1 - v0) * fy0;
            float nv1 = v0 + (v1 - v0) * fy1;
            x0 = nx0;
            y0 = ny0;
            x1 = nx1;
            y1 = ny1;
            u0 = nu0;
            u1 = nu1;
            v0 = nv0;
            v1 = nv1;
            tl = ntl;
            tr = ntr;
            bl = nbl;
            br = nbr;
         }

         if (this.quads * 16 + 16 > this.v.length) {
            this.v = Arrays.copyOf(this.v, this.v.length * 2);
            this.c = Arrays.copyOf(this.c, this.c.length * 2);
         }

         float inv = 1.0F / this.s;
         int i = this.quads * 16;
         this.put(i, x0 * inv, y1 * inv, u0, v1);
         this.put(i + 4, x1 * inv, y1 * inv, u1, v1);
         this.put(i + 8, x1 * inv, y0 * inv, u1, v0);
         this.put(i + 12, x0 * inv, y0 * inv, u0, v0);
         int j = this.quads * 4;
         this.c[j] = this.fade(bl);
         this.c[j + 1] = this.fade(br);
         this.c[j + 2] = this.fade(tr);
         this.c[j + 3] = this.fade(tl);
         this.quads++;
      }
   }

   private void put(int i, float x, float y, float u, float vv) {
      this.v[i] = x;
      this.v[i + 1] = y;
      this.v[i + 2] = u;
      this.v[i + 3] = vv;
   }

   private int fade(int argb) {
      return this.alpha >= 1.0F ? argb : Math.round((argb >>> 24) * this.alpha) << 24 | argb & 16777215;
   }

   private static int bilerp(int tl, int tr, int bl, int br, float fx, float fy) {
      return tl == tr && tl == bl && tl == br ? tl : Colors.mix(Colors.mix(tl, tr, fx), Colors.mix(bl, br, fx), fy);
   }

   public void flush() {
      if (this.quads != 0) {
         int tex = this.atlas.bind();
         float t = 1.0F / this.atlas.size();
         GlStateManager.enableTexture2D();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.disableAlpha();
         GlStateManager.shadeModel(7425);
         GlStateManager.bindTexture(tex);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         Tessellator tess = Tessellator.getInstance();
         WorldRenderer wr = tess.getWorldRenderer();
         wr.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);

         for (int q = 0; q < this.quads; q++) {
            for (int k = 0; k < 4; k++) {
               int i = q * 16 + k * 4;
               int col = this.c[q * 4 + k];
               wr.pos(this.v[i], this.v[i + 1], 0.0)
                  .tex(this.v[i + 2] * t, this.v[i + 3] * t)
                  .color(col >> 16 & 0xFF, col >> 8 & 0xFF, col & 0xFF, col >>> 24)
                  .endVertex();
            }
         }

         tess.draw();
         this.quads = 0;
         GlStateManager.shadeModel(7424);
         GlStateManager.enableAlpha();
         GlStateManager.disableBlend();
      }
   }
}
