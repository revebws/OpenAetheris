package dev.aetheris.mc189.gui.gfx;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.font.LineMetrics;
import java.awt.geom.Path2D.Float;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

final class Glyphs {
   static final int REGULAR = 0;
   static final int SEMIBOLD = 1;
   private static final int ICONS = 2;
   private static final String ASSETS = "/assets/aetheris/ui/";
   private static final Font[] FONTS = new Font[3];
   private static final Properties LUCIDE = new Properties();
   private final Atlas atlas;
   private final FontRenderContext frc = new FontRenderContext(null, true, true);
   private final Map<Long, Glyphs.Face> faces = new HashMap<>();
   private final Map<String, Glyphs.Glyph> icons = new HashMap<>();
   private BufferedImage scratch = new BufferedImage(64, 64, 2);
   private int generation;
   private static final float[][] LOGO;
   private static final float[] POINTER;

   static void load() {
      FontRenderContext frc = new FontRenderContext(null, true, true);
      BufferedImage image = new BufferedImage(16, 16, 2);
      Graphics2D g = image.createGraphics();

      for (Font f : new Font[]{FONTS[0].deriveFont(12.0F), new Font("Dialog", 0, 12)}) {
         f.getLineMetrics("Hg", frc);
         GlyphVector gv = f.createGlyphVector(frc, "A");
         gv.getPixelBounds(frc, 0.0F, 0.0F);
         g.drawGlyphVector(gv, 1.0F, 14.0F);
      }

      g.dispose();
   }

   Glyphs(Atlas atlas) {
      this.atlas = atlas;
      this.generation = atlas.generation();
   }

   private void check() {
      if (this.generation != this.atlas.generation()) {
         this.generation = this.atlas.generation();
         this.faces.clear();
         this.icons.clear();
      }
   }

   Glyphs.Face face(int family, float px) {
      this.check();
      int q = Math.max(4, Math.round(px * 4.0F));
      long key = (long)family << 32 | q;
      Glyphs.Face f = this.faces.get(key);
      if (f == null) {
         f = new Glyphs.Face(family, q / 4.0F);
         this.faces.put(key, f);
      }

      return f;
   }

   Glyphs.Glyph icon(String name, float px) {
      this.check();
      int q = Math.max(4, Math.round(px * 2.0F));
      String key = name + "@" + q;
      Glyphs.Glyph g = this.icons.get(key);
      if (g == null && !this.icons.containsKey(key)) {
         String code = LUCIDE.getProperty(name);
         g = code == null ? null : this.rasterise(FONTS[2].deriveFont(q / 2.0F), code);
         this.icons.put(key, g);
      }

      return g;
   }

   Glyphs.Glyph pointer(int part, float px) {
      this.check();
      int q = Math.max(2, Math.round(px * 4.0F));
      String key = "pointer" + part + "@" + q;
      Glyphs.Glyph g = this.icons.get(key);
      if (g == null && !this.icons.containsKey(key)) {
         float unit = q / 4.0F;
         int edge = (int)Math.ceil(2.0F * unit) + 1;
         int w = (int)Math.ceil(12.0F * unit) + 2 * edge;
         int h = (int)Math.ceil(19.0F * unit) + 2 * edge;
         Float path = new Float();
         path.moveTo(edge + POINTER[0] * unit, edge + POINTER[1] * unit);

         for (int i = 2; i < POINTER.length; i += 2) {
            path.lineTo(edge + POINTER[i] * unit, edge + POINTER[i + 1] * unit);
         }

         path.closePath();
         Graphics2D gr = this.graphics(w, h);
         gr.fill(path);
         if (part == 0) {
            gr.setStroke(new BasicStroke(2.0F * unit, 1, 1));
            gr.draw(path);
         }

         gr.dispose();
         Glyphs.Glyph var12 = new Glyphs.Glyph();
         var12.dx = -edge;
         var12.dy = -edge;
         g = this.store(var12, w, h);
         this.icons.put(key, g);
      }

      return g;
   }

   Glyphs.Glyph logo(int part, float px) {
      this.check();
      int size = Math.max(4, Math.round(px));
      String key = "logo" + part + "@" + size;
      Glyphs.Glyph g = this.icons.get(key);
      if (g == null && !this.icons.containsKey(key)) {
         int w = size + 2;
         Graphics2D gr = this.graphics(w, w);
         Float path = new Float();
         float[] pts = LOGO[part];
         path.moveTo(1.0F + pts[0] * size, 1.0F + pts[1] * size);

         for (int i = 2; i < pts.length; i += 2) {
            path.lineTo(1.0F + pts[i] * size, 1.0F + pts[i + 1] * size);
         }

         path.closePath();
         gr.fill(path);
         gr.dispose();
         Glyphs.Glyph var11 = new Glyphs.Glyph();
         var11.advance = size;
         var11.dx = -1;
         var11.dy = -1;
         g = this.store(var11, w, w);
         this.icons.put(key, g);
      }

      return g;
   }

   private Graphics2D graphics(int w, int h) {
      if (this.scratch.getWidth() < w || this.scratch.getHeight() < h) {
         this.scratch = new BufferedImage(Math.max(w, this.scratch.getWidth()), Math.max(h, this.scratch.getHeight()), 2);
      }

      Graphics2D g = this.scratch.createGraphics();
      g.setComposite(AlphaComposite.Clear);
      g.fillRect(0, 0, w, h);
      g.setComposite(AlphaComposite.SrcOver);
      g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
      g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
      g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
      g.setColor(Color.WHITE);
      return g;
   }

   private Glyphs.Glyph rasterise(Font font, String text) {
      GlyphVector gv = font.createGlyphVector(this.frc, text);
      Rectangle b = gv.getPixelBounds(this.frc, 0.0F, 0.0F);
      Glyphs.Glyph glyph = new Glyphs.Glyph();
      glyph.advance = gv.getGlyphMetrics(0).getAdvanceX();
      if (text.codePointCount(0, text.length()) > 1) {
         glyph.advance = (float)gv.getLogicalBounds().getWidth();
      }

      if (b.width > 0 && b.height > 0) {
         int w = b.width + 2;
         int h = b.height + 2;
         Graphics2D g = this.graphics(w, h);
         g.drawGlyphVector(gv, 1 - b.x, 1 - b.y);
         g.dispose();
         glyph.dx = b.x - 1;
         glyph.dy = b.y - 1;
         return this.store(glyph, w, h);
      } else {
         return glyph;
      }
   }

   private Glyphs.Glyph store(Glyphs.Glyph glyph, int w, int h) {
      int at = this.atlas.reserve(w, h);
      if (at < 0) {
         return glyph;
      } else {
         int[] px = ((DataBufferInt)this.scratch.getRaster().getDataBuffer()).getData();
         int stride = this.scratch.getWidth();
         byte[] alpha = new byte[w * h];

         for (int y = 0; y < h; y++) {
            for (int x = 0; x < w; x++) {
               alpha[y * w + x] = (byte)(px[y * stride + x] >>> 24);
            }
         }

         this.atlas.putAlpha(at, w, h, alpha);
         glyph.u = at & 65535;
         glyph.v = at >>> 16;
         glyph.w = w;
         glyph.h = h;
         return glyph;
      }
   }

   static {
      String[] files = new String[]{"Inter-Regular.ttf", "Inter-SemiBold.ttf", "lucide.ttf"};

      try {
         for (int i = 0; i < files.length; i++) {
            try (InputStream in = Glyphs.class.getResourceAsStream("/assets/aetheris/ui/" + files[i])) {
               FONTS[i] = Font.createFont(0, in);
            }
         }

         try (InputStream in = Glyphs.class.getResourceAsStream("/assets/aetheris/ui/icons.properties")) {
            LUCIDE.load(in);
         }
      } catch (Exception var9) {
         throw new IllegalStateException("Unable to load the menu fonts", var9);
      }

      LOGO = new float[][]{{0.01F, 0.9F, 0.46F, 0.08F, 0.59F, 0.08F, 0.66F, 0.22F, 0.29F, 0.9F}, {0.71F, 0.32F, 0.99F, 0.9F, 0.71F, 0.9F, 0.57F, 0.58F}};
      POINTER = new float[]{0.0F, 0.0F, 0.0F, 16.4F, 3.7F, 13.0F, 6.2F, 18.8F, 8.7F, 17.7F, 6.3F, 12.1F, 11.6F, 12.1F};
   }

   final class Face {
      final Font font;
      final Font fallback;
      final float ascent;
      final float descent;
      private final Glyphs.Glyph[] latin = new Glyphs.Glyph[8704];
      private final Map<Integer, Glyphs.Glyph> other = new HashMap<>();

      Face(int family, float px) {
         this.font = Glyphs.FONTS[family].deriveFont(px);
         this.fallback = new Font("Dialog", 0, 1).deriveFont(family == 1 ? 1 : 0, px);
         LineMetrics lm = this.font.getLineMetrics("Hg", Glyphs.this.frc);
         this.ascent = lm.getAscent();
         this.descent = lm.getDescent();
      }

      Glyphs.Glyph glyph(int cp) {
         Glyphs.Glyph g = cp < this.latin.length ? this.latin[cp] : this.other.get(cp);
         if (g == null) {
            g = Glyphs.this.rasterise(this.font.canDisplay(cp) ? this.font : this.fallback, new String(Character.toChars(cp)));
            if (cp < this.latin.length) {
               this.latin[cp] = g;
            } else {
               this.other.put(cp, g);
            }
         }

         return g;
      }

      float advance(String s) {
         float w = 0.0F;
         int i = 0;

         while (i < s.length()) {
            int cp = s.codePointAt(i);
            i += Character.charCount(cp);
            w += this.glyph(cp).advance;
         }

         return w;
      }

      int fitting(String s, float room, float scale) {
         float w = 0.0F;
         int i = 0;

         while (i < s.length()) {
            int cp = s.codePointAt(i);
            w += this.glyph(cp).advance;
            if (w / scale > room) {
               return i;
            }

            i += Character.charCount(cp);
         }

         return s.length();
      }
   }

   static final class Glyph {
      int u;
      int v;
      int w;
      int h;
      int dx;
      int dy;
      float advance;
   }
}
