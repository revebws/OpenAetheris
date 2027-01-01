package dev.aetheris.mc189.modules;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.CellsSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.AetherisClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_21461336;
import net.minecraft.unmapped.C_24654288;
import net.minecraft.unmapped.C_25850426;
import net.minecraft.unmapped.C_29058632;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_46126015;

public final class Crosshair extends Module {
   private static final float DIAGONAL = 0.70710677F;
   private static final int SEGMENTS = 32;
   private static final float BEHIND = -900.0F;
   private static final float[] CIRCLE = new float[41];
   private final EnumSetting<Crosshair.Shape> shape = this.add(new EnumSetting<>("shape", "Shape", Crosshair.Shape.CROSS));
   private final CellsSetting drawing = this.add(
         new CellsSetting(
            "drawing",
            "Drawing",
            "...............",
            "...............",
            "...............",
            ".......#.......",
            ".......#.......",
            ".......#.......",
            "...............",
            "...###.#.###...",
            "...............",
            ".......#.......",
            ".......#.......",
            ".......#.......",
            "...............",
            "...............",
            "..............."
         )
      )
      .describe("Click or drag to draw, right-click to erase.")
      .visibleWhen(() -> this.shape.get() == Crosshair.Shape.DRAWN);
   private final SliderSetting scale = this.add(new SliderSetting("scale", "Scale", 100.0, 50.0, 300.0, 25.0).suffix("%")).visibleWhen(() -> !this.built());
   private final BooleanSetting invert = this.add(new BooleanSetting("invert", "Invert the background", false))
      .describe("Like the game's own crosshair: light on dark and dark on light, without a color.");
   private final ColorSetting color = this.add(new ColorSetting("color", "Color", -9183041, false)).visibleWhen(() -> !this.invert.get());
   private final BooleanSetting dot = this.add(new BooleanSetting("dot", "Center dot", false))
      .visibleWhen(() -> this.shape.get() != Crosshair.Shape.DOT && this.built());
   private final SliderSetting dotSize = this.add(new SliderSetting("dotSize", "Dot size", 1.0, 1.0, 8.0, 1.0).suffix(" px")).visibleWhen(this::hasDot);
   private final BooleanSetting roundDot = this.add(new BooleanSetting("roundDot", "Round dot", false)).visibleWhen(this::hasDot);
   private final BooleanSetting customDot = this.add(new BooleanSetting("customDot", "Separate dot color", false))
      .visibleWhen(() -> this.dot.get() && this.shape.get() != Crosshair.Shape.DOT && this.built() && !this.invert.get());
   private final ColorSetting dotColor = this.add(new ColorSetting("dotColor", "Dot color", -1, false))
      .visibleWhen(() -> this.customDot.isVisible() && this.customDot.get());
   private final SliderSetting length = this.add(new SliderSetting("length", "Size", 4.0, 1.0, 15.0, 1.0).suffix(" px"))
      .visibleWhen(() -> this.shape.get() != Crosshair.Shape.DOT && this.built());
   private final BooleanSetting separateHeight = this.add(new BooleanSetting("separateHeight", "Adjust height", false))
      .visibleWhen(() -> this.shape.get() == Crosshair.Shape.CROSS || this.shape.get() == Crosshair.Shape.SQUARE || this.shape.get() == Crosshair.Shape.CORNERS);
   private final SliderSetting height = this.add(new SliderSetting("height", "Height", 4.0, 1.0, 15.0, 1.0).suffix(" px"))
      .visibleWhen(() -> this.separateHeight.isVisible() && this.separateHeight.get());
   private final SliderSetting gap = this.add(new SliderSetting("gap", "Gap", 2.0, 0.0, 8.0, 1.0).suffix(" px"))
      .visibleWhen(
         () -> this.shape.get() == Crosshair.Shape.CROSS
            || this.shape.get() == Crosshair.Shape.X
            || this.shape.get() == Crosshair.Shape.CORNERS
            || this.shape.get() == Crosshair.Shape.CHEVRON
      );
   private final SliderSetting thickness = this.add(new SliderSetting("thickness", "Thickness", 1.0, 1.0, 5.0, 1.0).suffix(" px"))
      .visibleWhen(() -> this.shape.get() != Crosshair.Shape.DOT && this.built());
   private final BooleanSetting top = this.add(new BooleanSetting("top", "Top line", true)).visibleWhen(() -> this.shape.get() == Crosshair.Shape.CROSS);
   private final BooleanSetting outline = this.add(new BooleanSetting("outline", "Outline", true))
      .visibleWhen(() -> this.shape.get() != Crosshair.Shape.MINECRAFT && !this.invert.get());
   private final ColorSetting border = this.add(new ColorSetting("border", "Outline color", -1342177280, true))
      .visibleWhen(() -> this.outline.isVisible() && this.outline.get());
   private final SliderSetting weight = this.add(new SliderSetting("weight", "Outline width", 0.5, 0.5, 2.0, 0.5).suffix(" px"))
      .visibleWhen(() -> this.outline.isVisible() && this.outline.get());
   private final BooleanSetting dynamic = this.add(new BooleanSetting("dynamic", "Target colors", false))
      .describe("Uses the visible entity under the vanilla crosshair.")
      .visibleWhen(() -> !this.invert.get());
   private final ColorSetting players = this.add(new ColorSetting("players", "Players", -36495, false)).visibleWhen(this::byTarget);
   private final ColorSetting teammates = this.add(new ColorSetting("teammates", "Teammates", -9183041, false)).visibleWhen(this::byTarget);
   private final ColorSetting hostile = this.add(new ColorSetting("hostile", "Hostile mobs", -20123, false)).visibleWhen(this::byTarget);
   private final ColorSetting creatures = this.add(new ColorSetting("creatures", "Other mobs", -6367489, false)).visibleWhen(this::byTarget);
   private final BooleanSetting thirdPerson = this.add(new BooleanSetting("thirdPerson", "Show in third person", true));
   private float[] cover;
   private int coverVersion = -1;
   private float coverCell;
   private float coverMargin;

   public Crosshair() {
      super("crosshair", "Crosshair", "Pick a shape or draw your own, with an outline and target colors.", Category.VISUAL, false);
   }

   private boolean hasDot() {
      return this.shape.get() == Crosshair.Shape.DOT || this.dot.get() && this.built();
   }

   private boolean built() {
      return this.shape.get() != Crosshair.Shape.MINECRAFT && this.shape.get() != Crosshair.Shape.DRAWN;
   }

   private boolean byTarget() {
      return this.dynamic.get() && !this.invert.get();
   }

   public void draw(float x, float y) {
      Minecraft mc = Minecraft.m_20213497();
      if (this.thirdPerson.get() || mc.f_58088711.f_33865429 == 0) {
         ScaledResolution screen = AetherisClient.hud().resolution(mc);
         int tint = this.invert.get() ? -1 : (this.dynamic.get() ? this.targetColor(mc) : this.color.get());
         if (this.shape.get() == Crosshair.Shape.MINECRAFT) {
            this.texture(x + 0.5F, y + 0.5F, tint, this.invert.get());
         } else {
            x += (float)(screen.m_31221441() * 0.5 - screen.m_39119333() / 2);
            y += (float)(screen.m_98453558() * 0.5 - screen.m_16103615() / 2);
            int factor = screen.m_51467571();
            float half = (this.shape.get() == Crosshair.Shape.DRAWN ? this.cell() : (this.hasDot() ? this.dotSize.getFloat() : this.thickness.getFloat()))
               * factor
               * 0.5F;
            x = (Math.round(x * factor - half) + half) / factor;
            y = (Math.round(y * factor - half) + half) / factor;
            float margin = (float)Math.max(1, Math.round(this.weight.getFloat() * factor)) / factor;
            this.render(x, y, margin, tint, this.invert.get());
         }
      }
   }

   public void preview(float x, float y) {
      int tint = this.invert.get() ? -1 : this.color.get();
      if (this.shape.get() == Crosshair.Shape.MINECRAFT) {
         this.texture(x, y, tint, false);
      } else {
         this.render(x, y, this.weight.getFloat(), tint, false);
      }
   }

   private float cell() {
      return this.scale.getFloat() / 100.0F;
   }

   private static void blend(boolean inverting) {
      GlStateManager.enableBlend();
      if (inverting) {
         GlStateManager.tryBlendFuncSeparate(775, 769, 1, 0);
      } else {
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      }
   }

   private void texture(float x, float y, int tint, boolean inverting) {
      float size = 16.0F * this.cell();
      float left = x - 7.5F * this.cell();
      float top = y - 7.5F * this.cell();
      blend(inverting);
      GlStateManager.enableAlpha();
      Minecraft.m_20213497().m_65924382().m_69671809(C_29058632.f_01232700);
      GlStateManager.color((tint >> 16 & 0xFF) / 255.0F, (tint >> 8 & 0xFF) / 255.0F, (tint & 0xFF) / 255.0F, 1.0F);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer w = tessellator.getWorldRenderer();
      w.begin(7, DefaultVertexFormats.POSITION_TEX);
      w.pos(left, top + size, 0.0).tex(0.0, 0.0625).endVertex();
      w.pos(left + size, top + size, 0.0).tex(0.0625, 0.0625).endVertex();
      w.pos(left + size, top, 0.0).tex(0.0625, 0.0).endVertex();
      w.pos(left, top, 0.0).tex(0.0, 0.0).endVertex();
      tessellator.draw();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private int targetColor(Minecraft mc) {
      C_24654288 hit = mc.f_81460813;
      if (mc.f_28396371 != null && hit != null && hit.f_92820457 == C_25850426.f_19478796) {
         C_42232651 target = hit.f_38514196;
         if (target == null || target.m_92789396(mc.f_28396371)) {
            return this.color.get();
         } else if (target instanceof C_40996800 player) {
            return mc.f_28396371.m_49692479(player) ? this.teammates.get() : this.players.get();
         } else if (target instanceof C_46126015) {
            return this.hostile.get();
         } else {
            return target instanceof C_21461336 ? this.creatures.get() : this.color.get();
         }
      } else {
         return this.color.get();
      }
   }

   private void render(float x, float y, float margin, int tint, boolean inverting) {
      blend(inverting);
      if (inverting) {
         GlStateManager.depthFunc(513);
         GlStateManager.pushMatrix();
         GlStateManager.translate(0.0F, 0.0F, -900.0F);
      }

      GlStateManager.disableTexture2D();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
      Tessellator tessellator = Tessellator.getInstance();
      WorldRenderer vertices = tessellator.getWorldRenderer();
      vertices.begin(7, DefaultVertexFormats.POSITION_COLOR);
      if (this.outline.get() && !this.invert.get() && this.border.get() >>> 24 != 0) {
         this.layer(vertices, x, y, margin, this.border.get(), this.border.get());
      }

      boolean ownDot = this.shape.get() != Crosshair.Shape.DOT && this.customDot.get() && !this.invert.get();
      this.layer(vertices, x, y, 0.0F, tint, ownDot ? this.dotColor.get() : tint);
      tessellator.draw();
      if (inverting) {
         GlStateManager.popMatrix();
         GlStateManager.depthFunc(515);
      }

      GlStateManager.enableTexture2D();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private void layer(WorldRenderer w, float x, float y, float margin, int tint, int center) {
      float lengthX = this.length.getFloat();
      float lengthY = this.separateHeight.get() ? this.height.getFloat() : lengthX;
      float half = this.thickness.getFloat() * 0.5F + margin;
      float from = this.gap.getFloat() - margin;
      float to = this.gap.getFloat() + lengthX + margin;
      float endY = this.gap.getFloat() + lengthY + margin;
      switch ((Crosshair.Shape)this.shape.get()) {
         case CROSS:
            rect(w, x - to, y - half, x - from, y + half, tint);
            rect(w, x + from, y - half, x + to, y + half, tint);
            if (this.top.get()) {
               rect(w, x - half, y - endY, x + half, y - from, tint);
            }

            rect(w, x - half, y + from, x + half, y + endY, tint);
            break;
         case X:
         case CHEVRON:
            if (this.shape.get() == Crosshair.Shape.X) {
               diagonal(w, x, y, -0.70710677F, -0.70710677F, from, to, half, tint);
               diagonal(w, x, y, 0.70710677F, -0.70710677F, from, to, half, tint);
            }

            diagonal(w, x, y, -0.70710677F, 0.70710677F, from, to, half, tint);
            diagonal(w, x, y, 0.70710677F, 0.70710677F, from, to, half, tint);
            break;
         case CIRCLE:
         case DIAMOND:
            boolean diamond = this.shape.get() == Crosshair.Shape.DIAMOND;
            float stroke = diamond ? half / 0.70710677F : half;
            ring(w, x, y, lengthX + stroke, Math.max(0.0F, lengthX - stroke), diamond ? 8 : 1, tint);
            break;
         case SQUARE:
         case CORNERS:
            float offset = this.shape.get() == Crosshair.Shape.CORNERS ? this.gap.getFloat() : 0.0F;
            frame(w, x, y, lengthX + offset, lengthY + offset, half, Math.max(0.0F, offset - margin), tint);
         case DOT:
         case MINECRAFT:
         default:
            break;
         case DRAWN:
            this.drawing(w, x - this.drawing.columns() * this.cell() / 2.0F, y - this.drawing.rows() * this.cell() / 2.0F, margin, tint);
      }

      if (this.hasDot()) {
         float size = this.dotSize.getFloat() * 0.5F + margin;
         if (this.roundDot.get()) {
            ring(w, x, y, size, 0.0F, 2, center);
         } else {
            rect(w, x - size, y - size, x + size, y + size, center);
         }
      }
   }

   private void drawing(WorldRenderer w, float left, float top, float margin, int tint) {
      float cell = this.cell();
      if (margin > 0.0F) {
         if (this.cover == null || this.coverVersion != this.drawing.version() || this.coverCell != cell || this.coverMargin != margin) {
            this.cover = CellShape.cover(this.drawing, cell, margin);
            this.coverVersion = this.drawing.version();
            this.coverCell = cell;
            this.coverMargin = margin;
         }

         for (int i = 0; i < this.cover.length; i += 4) {
            rect(w, left + this.cover[i], top + this.cover[i + 1], left + this.cover[i + 2], top + this.cover[i + 3], tint);
         }
      } else {
         for (int y = 0; y < this.drawing.rows(); y++) {
            int row = this.drawing.row(y);

            for (int x = 0; row >> x != 0; x++) {
               int from = x;

               while ((row >> x & 1) != 0) {
                  x++;
               }

               if (x > from) {
                  rect(w, left + from * cell, top + y * cell, left + x * cell, top + (y + 1) * cell, tint);
               }
            }
         }
      }
   }

   private static void diagonal(WorldRenderer w, float x, float y, float dx, float dy, float start, float end, float half, int color) {
      float x1 = x + start * dx;
      float y1 = y + start * dy;
      float x2 = x + end * dx;
      float y2 = y + end * dy;
      float ox = -dy * half;
      float oy = dx * half;
      vertex(w, x1 + ox, y1 + oy, color);
      vertex(w, x2 + ox, y2 + oy, color);
      vertex(w, x2 - ox, y2 - oy, color);
      vertex(w, x1 - ox, y1 - oy, color);
   }

   private static void frame(WorldRenderer w, float x, float y, float rx, float ry, float half, float hole, int color) {
      float outerX = rx + half;
      float outerY = ry + half;
      float innerX = Math.max(0.0F, rx - half);
      float innerY = Math.max(0.0F, ry - half);

      for (int sign = -1; sign <= 1; sign += 2) {
         float top = sign == -1 ? y - outerY : y + innerY;
         float bottom = sign == -1 ? y - innerY : y + outerY;
         rect(w, x - outerX, top, x - hole, bottom, color);
         rect(w, x + hole, top, x + outerX, bottom, color);
         if (innerY > hole) {
            top = sign == -1 ? y - innerY : y + hole;
            bottom = sign == -1 ? y - hole : y + innerY;
            rect(w, x - outerX, top, x - innerX, bottom, color);
            rect(w, x + innerX, top, x + outerX, bottom, color);
         }
      }
   }

   private static void ring(WorldRenderer w, float x, float y, float outer, float inner, int step, int color) {
      float dx = 1.0F;
      float dy = 0.0F;

      for (int i = step; i <= 32; i += step) {
         vertex(w, x + dx * outer, y + dy * outer, color);
         vertex(w, x + dx * inner, y + dy * inner, color);
         dx = CIRCLE[i + 8];
         dy = CIRCLE[i];
         vertex(w, x + dx * inner, y + dy * inner, color);
         vertex(w, x + dx * outer, y + dy * outer, color);
      }
   }

   private static void rect(WorldRenderer w, float left, float top, float right, float bottom, int color) {
      vertex(w, left, bottom, color);
      vertex(w, right, bottom, color);
      vertex(w, right, top, color);
      vertex(w, left, top, color);
   }

   private static void vertex(WorldRenderer w, float x, float y, int color) {
      w.pos(x, y, 0.0).color(color >> 16 & 0xFF, color >> 8 & 0xFF, color & 0xFF, color >>> 24).endVertex();
   }

   static {
      for (int i = 0; i < CIRCLE.length; i++) {
         CIRCLE[i] = (float)Math.sin(i * (Math.PI / 16));
      }
   }

   private static enum Shape {
      CROSS("Cross"),
      X("Diagonal"),
      CIRCLE("Circle"),
      SQUARE("Square"),
      DIAMOND("Diamond"),
      CORNERS("Corners"),
      CHEVRON("Chevron"),
      DOT("Dot"),
      MINECRAFT("Minecraft's own"),
      DRAWN("Your drawing");

      private final String label;

      private Shape(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
