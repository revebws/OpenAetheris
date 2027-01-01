package dev.aetheris.ui;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.font.GlyphVector;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D.Float;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Objects;
import java.util.Properties;

public final class MenuSurface {
   public static final int PANEL = -15328994;
   public static final int SIDE = -15657959;
   public static final int ROW = -14802134;
   public static final int HOVER = -14143688;
   public static final int ACCENT = -9183041;
   public static final int TEXT = -920330;
   public static final int MUTED = -6116168;
   public static final int BORDER = -13617601;
   private static final String ASSETS = "/assets/aetheris/ui/";
   private static final Font[] FONTS = new Font[3];
   private static final Properties ICONS = new Properties();
   private static final int RECT = 0;
   private static final int TYPE = 1;
   private static final int CLIP = 2;
   private static final int CLEAR_CLIP = 3;
   private static final int LOGO = 4;
   private final ArrayList<MenuSurface.Op> ops = new ArrayList<>();
   private final Font[][] sizes = new Font[3][48];
   private final Float rect = new Float();
   private BufferedImage image;
   private Graphics2D g;
   private float scale;
   private float ox;
   private float oy;
   private int count;
   private int previous = -1;
   private boolean dirty;

   public static float scaleFor(int width, int height) {
      return Math.max(1.0F, Math.min(3.0F, Math.round(Math.min(width / 1100.0F, height / 680.0F) * 4.0F) / 4.0F));
   }

   public static int panelWidth(int width) {
      return Math.max(1, Math.min(width - 24, 730));
   }

   public static int panelHeight(int height) {
      return Math.max(1, Math.min(height - 24, 474));
   }

   public static int sideWidth(int w) {
      return Math.min(176, Math.max(98, w / 4));
   }

   public void begin(int w, int h, float factor) {
      int pw = (int)Math.ceil(w * factor);
      int ph = (int)Math.ceil(h * factor);
      if (this.image == null || pw != this.pixelWidth() || ph != this.pixelHeight() || this.scale != factor) {
         if (this.g != null) {
            this.g.dispose();
         }

         this.image = new BufferedImage(pw, ph, 2);
         this.scale = factor;
         this.g = this.image.createGraphics();
         this.g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
         this.g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
         this.g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);

         for (Font[] fonts : this.sizes) {
            Arrays.fill(fonts, null);
         }

         this.previous = -1;
      }

      this.dirty = false;
      this.count = 0;
      this.ox = this.oy = 0.0F;
   }

   public void offset(float x, float y) {
      this.ox = x;
      this.oy = y;
   }

   public int pixelWidth() {
      return this.image.getWidth();
   }

   public int pixelHeight() {
      return this.image.getHeight();
   }

   public int[] pixels() {
      return ((DataBufferInt)this.image.getRaster().getDataBuffer()).getData();
   }

   private Font font(int family, int size) {
      Font f = this.sizes[family][size];
      if (f == null) {
         this.sizes[family][size] = f = FONTS[family].deriveFont(size * this.scale);
      }

      return f;
   }

   private void add(int kind, float x, float y, float w, float h, float r, int color, Font font, String text) {
      if (this.count == this.ops.size()) {
         this.ops.add(new MenuSurface.Op());
      }

      MenuSurface.Op op = this.ops.get(this.count++);
      x += this.ox;
      y += this.oy;
      if (op.kind != kind
         || op.x != x
         || op.y != y
         || op.w != w
         || op.h != h
         || op.radius != r
         || op.color != color
         || op.font != font
         || !Objects.equals(op.text, text)) {
         op.kind = kind;
         op.x = x;
         op.y = y;
         op.w = w;
         op.h = h;
         op.radius = r;
         op.color = color;
         op.font = font;
         op.text = text;
         this.dirty = true;
      }
   }

   public boolean finish() {
      if (!this.dirty && this.previous == this.count) {
         return false;
      } else {
         this.previous = this.count;
         this.dirty = false;
         this.g.setClip(null);
         this.g.setComposite(AlphaComposite.Clear);
         this.g.fillRect(0, 0, this.pixelWidth(), this.pixelHeight());
         this.g.setComposite(AlphaComposite.SrcOver);

         for (int i = 0; i < this.count; i++) {
            MenuSurface.Op op = this.ops.get(i);
            int x = Math.round(op.x * this.scale);
            int y = Math.round(op.y * this.scale);
            int w = Math.round((op.x + op.w) * this.scale) - x;
            int h = Math.round((op.y + op.h) * this.scale) - y;
            this.g.setColor(new Color(op.color, true));
            switch (op.kind) {
               case 1:
                  this.g.setFont(op.font);
                  FontMetrics fm = this.g.getFontMetrics();
                  if (op.radius != 0.0F) {
                     GlyphVector glyph = op.font.createGlyphVector(this.g.getFontRenderContext(), op.text);
                     Rectangle2D bounds = glyph.getVisualBounds();
                     this.g.drawGlyphVector(glyph, (float)(x - bounds.getCenterX()), (float)(y - bounds.getCenterY()));
                  } else {
                     this.g.drawString(op.text, x, y + Math.round((fm.getAscent() - fm.getDescent()) * 0.5F));
                  }
                  break;
               case 2:
                  this.g.setClip(x, y, w, h);
                  break;
               case 3:
                  this.g.setClip(null);
                  break;
               case 4:
                  java.awt.geom.Path2D.Float p = new java.awt.geom.Path2D.Float();
                  p.moveTo((float)x, (float)(y + h));
                  p.lineTo(x + w * 0.46, (double)y);
                  p.lineTo(x + w * 0.61, (double)y);
                  p.lineTo((float)(x + w), (float)(y + h));
                  p.lineTo(x + w * 0.76, (double)(y + h));
                  p.lineTo(x + w * 0.52, y + h * 0.35);
                  p.lineTo(x + w * 0.25, (double)(y + h));
                  p.closePath();
                  this.g.fill(p);
                  this.g.fillOval(Math.round(x + w * 0.42F), Math.round(y + h * 0.79F), Math.round(w * 0.16F), Math.round(w * 0.16F));
                  break;
               default:
                  float d = op.radius * 2.0F * this.scale;
                  this.rect.setRoundRect((float)x, (float)y, (float)w, (float)h, d, d);
                  this.g.fill(this.rect);
            }
         }

         return true;
      }
   }

   public void dispose() {
      if (this.g != null) {
         this.g.dispose();
      }

      this.g = null;
      this.image = null;
      this.ops.clear();
   }

   public void clip(float x, float y, float w, float h) {
      this.add(2, x, y, w, h, 0.0F, 0, null, null);
   }

   public void unclip() {
      this.add(3, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0, null, null);
   }

   public void round(float x, float y, float w, float h, float radius, int color) {
      if (w > 0.0F && h > 0.0F) {
         this.add(0, x, y, w, h, radius, color, null, null);
      }
   }

   public int width(String text, int size, boolean bold) {
      return (int)Math.ceil(this.g.getFontMetrics(this.font(bold ? 1 : 0, size)).stringWidth(text) / this.scale);
   }

   public void text(String s, float x, float centerY, int size, int color, boolean bold) {
      this.add(1, x, centerY, 0.0F, 0.0F, 0.0F, color, this.font(bold ? 1 : 0, size), s);
   }

   public void icon(String name, float x, float y, int size, int color) {
      String glyph = ICONS.getProperty(name);
      if (glyph != null) {
         this.add(1, x, y, 0.0F, 0.0F, 1.0F, color, this.font(2, size), glyph);
      }
   }

   public static int mix(int a, int b, float t) {
      int f = Math.round(Math.min(1.0F, Math.max(0.0F, t)) * 256.0F);
      int rb = (a & 16711935) * (256 - f) + (b & 16711935) * f >>> 8;
      int green = (a & 0xFF00) * (256 - f) + (b & 0xFF00) * f >>> 8;
      return 0xFF000000 | rb & 16711935 | green & 0xFF00;
   }

   public void shell(int w, int h, int side, String title, boolean closeHover) {
      this.round(0.0F, 0.0F, w, h, 15.0F, -13617601);
      this.round(1.0F, 1.0F, w - 2, h - 2, 14.0F, -15328994);
      this.clip(0.0F, 0.0F, side, h);
      this.round(1.0F, 1.0F, w - 2, h - 2, 14.0F, -15657959);
      this.unclip();
      this.round(side, 1.0F, 1.0F, h - 2, 0.0F, -13617601);
      this.add(4, side < 135 ? 12.0F : 21.0F, 22.0F, 22.0F, 20.0F, 0.0F, -9183041, null, null);
      if (side >= 116) {
         this.text("Aetheris", side < 135 ? 40.0F : 52.0F, 32.0F, side < 135 ? 15 : 18, -920330, true);
      }

      this.text(title, side + 24, 32.0F, 19, -920330, true);
      if (closeHover) {
         this.round(w - 47, 17.0F, 30.0F, 30.0F, 7.0F, -14143688);
      }

      this.icon("x", w - 32, 32.0F, 17, closeHover ? -920330 : -6116168);
   }

   public void nav(int x, int y, int w, String icon, String text, boolean selected, float hover) {
      if (selected || hover > 0.0F) {
         this.round(x, y, w, 36.0F, 8.0F, selected ? -14863311 : mix(-15657959, -14802134, hover));
      }

      int color = selected ? -9183041 : mix(-6116168, -920330, hover);

      String glyph = switch (icon) {
         case "HUD" -> "panels-top-left";
         case "Gameplay" -> "gamepad-2";
         case "Visual" -> "eye";
         case "Performance" -> "gauge";
         case "Video" -> "monitor";
         case "Client" -> "settings-2";
         default -> icon;
      };
      if (w >= 100) {
         this.icon(glyph, x + 20, y + 18, 17, color);
      }

      this.text(text, x + (w >= 100 ? 39 : 6), y + 18, w < 100 ? 12 : 14, color, selected);
   }

   public void row(int x, int y, int w, int h, float hover) {
      this.round(x, y, w, h, 8.0F, mix(-14802134, -14143688, hover));
   }

   public void toggle(int right, int centerY, float progress) {
      this.round(right - 32, centerY - 9, 32.0F, 18.0F, 9.0F, mix(-12235431, -9183041, progress));
      this.round(right - 29 + Math.round(14.0F * progress), centerY - 6, 12.0F, 12.0F, 6.0F, mix(-920330, -15521244, progress));
   }

   public void slider(int left, int right, int centerY, float progress) {
      int len = right - left;
      int fill = Math.round(len * Math.max(0.0F, Math.min(1.0F, progress)));
      this.round(left, centerY - 2, len, 4.0F, 2.0F, -12761519);
      this.round(left, centerY - 2, fill, 4.0F, 2.0F, -9183041);
      this.round(left + fill - 6, centerY - 6, 12.0F, 12.0F, 6.0F, -920330);
   }

   static {
      try {
         String[] files = new String[]{"Inter-Regular.ttf", "Inter-SemiBold.ttf", "lucide.ttf"};

         for (int i = 0; i < files.length; i++) {
            try (InputStream in = MenuSurface.class.getResourceAsStream("/assets/aetheris/ui/" + files[i])) {
               FONTS[i] = Font.createFont(0, in);
            }
         }

         try (InputStream in = MenuSurface.class.getResourceAsStream("/assets/aetheris/ui/icons.properties")) {
            ICONS.load(in);
         }
      } catch (Exception var9) {
         throw new IllegalStateException("Unable to load menu fonts", var9);
      }
   }

   private static final class Op {
      int kind;
      int color;
      float x;
      float y;
      float w;
      float h;
      float radius;
      String text;
      Font font;
   }
}
