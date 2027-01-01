package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.SliderSetting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_42232651;
import org.lwjgl.opengl.GL11;

public final class ChunkBorders extends Module {
   public final ColorSetting color = this.add(new ColorSetting("color", "Chunk color", -8115, true)).describe("The edges of the chunk you are in.");
   public final BooleanSetting grid = this.add(new BooleanSetting("grid", "Grid", true)).describe("Lines every two blocks on the walls of your chunk.");
   public final ColorSetting gridColor = this.add(new ColorSetting("gridColor", "Grid color", 1728045133, true)).visibleWhen(this.grid::get);
   public final BooleanSetting neighbours = this.add(new BooleanSetting("neighbours", "Nearby chunks", true))
      .describe("The corners of the eight chunks around yours.");
   public final ColorSetting neighbourColor = this.add(new ColorSetting("neighbourColor", "Nearby color", -43691, true)).visibleWhen(this.neighbours::get);
   public final SliderSetting width = this.add(new SliderSetting("width", "Line width", 2.0, 1.0, 5.0, 0.5).suffix(" px"));

   public ChunkBorders() {
      super("chunkborders", "Chunk Borders", "Shows the edges of the chunk you are in.", Category.VISUAL, false);
   }

   public void render(Minecraft mc) {
      C_42232651 viewer = mc.getRenderViewEntity();
      if (this.isEnabled() && viewer != null && mc.f_26407825 != null) {
         C_32232284 rm = mc.getRenderManager();
         double cx = rm.f_38088493;
         double cy = rm.f_85335818;
         double cz = rm.f_51446732;
         int x0 = (int)Math.floor(viewer.f_78826675) >> 4 << 4;
         int z0 = (int)Math.floor(viewer.f_97691941) >> 4 << 4;
         int top = mc.f_26407825.m_98920689();
         GlStateManager.disableTexture2D();
         GlStateManager.disableLighting();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.depthMask(false);
         GL11.glLineWidth(this.width.getFloat());
         Tessellator t = Tessellator.getInstance();
         WorldRenderer w = t.getWorldRenderer();
         w.begin(1, DefaultVertexFormats.POSITION_COLOR);
         if (this.neighbours.get()) {
            int c = this.neighbourColor.get();

            for (int i = -1; i <= 2; i++) {
               for (int j = -1; j <= 2; j++) {
                  if (i != 0 && i != 1 || j != 0 && j != 1) {
                     vertical(w, x0 + i * 16 - cx, z0 + j * 16 - cz, -cy, top - cy, c);
                  }
               }
            }
         }

         if (this.grid.get()) {
            int c = this.gridColor.get();

            for (int k = 2; k < 16; k += 2) {
               vertical(w, x0 + k - cx, z0 - cz, -cy, top - cy, c);
               vertical(w, x0 + k - cx, z0 + 16 - cz, -cy, top - cy, c);
               vertical(w, x0 - cx, z0 + k - cz, -cy, top - cy, c);
               vertical(w, x0 + 16 - cx, z0 + k - cz, -cy, top - cy, c);
            }

            for (int y = 2; y < top; y += 2) {
               if (y % 16 != 0) {
                  ring(w, x0 - cx, z0 - cz, y - cy, c);
               }
            }
         }

         int c = this.color.get();

         for (int yx = 0; yx <= top; yx += 16) {
            ring(w, x0 - cx, z0 - cz, yx - cy, c);
         }

         vertical(w, x0 - cx, z0 - cz, -cy, top - cy, c);
         vertical(w, x0 + 16 - cx, z0 - cz, -cy, top - cy, c);
         vertical(w, x0 - cx, z0 + 16 - cz, -cy, top - cy, c);
         vertical(w, x0 + 16 - cx, z0 + 16 - cz, -cy, top - cy, c);
         t.draw();
         GL11.glLineWidth(2.0F);
         GlStateManager.depthMask(true);
         GlStateManager.disableBlend();
         GlStateManager.enableTexture2D();
      }
   }

   private static void vertical(WorldRenderer w, double x, double z, double y0, double y1, int c) {
      line(w, x, y0, z, x, y1, z, c);
   }

   private static void ring(WorldRenderer w, double x, double z, double y, int c) {
      line(w, x, y, z, x + 16.0, y, z, c);
      line(w, x + 16.0, y, z, x + 16.0, y, z + 16.0, c);
      line(w, x + 16.0, y, z + 16.0, x, y, z + 16.0, c);
      line(w, x, y, z + 16.0, x, y, z, c);
   }

   private static void line(WorldRenderer w, double x0, double y0, double z0, double x1, double y1, double z1, int c) {
      int r = c >> 16 & 0xFF;
      int g = c >> 8 & 0xFF;
      int b = c & 0xFF;
      int a = c >>> 24;
      w.pos(x0, y0, z0).color(r, g, b, a).endVertex();
      w.pos(x1, y1, z1).color(r, g, b, a).endVertex();
   }
}
