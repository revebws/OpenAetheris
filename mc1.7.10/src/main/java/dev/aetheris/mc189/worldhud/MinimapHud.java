package dev.aetheris.mc189.worldhud;

import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.hud.Anchor;
import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.HudModule;
import dev.aetheris.mc189.features.Features;
import dev.aetheris.mc189.features.WaypointStore;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.hud.HudIcons;
import dev.aetheris.mc189.hud.McHudCanvas;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.module.MapView;
import dev.aetheris.module.SurfaceMap;
import java.util.List;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_13378080;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_88095733;
import net.minecraft.unmapped.C_89604096;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.util.BlockPos;

public final class MinimapHud extends HudModule {
   private static final int NEW_CHUNKS = 8;
   private static final int PAINTED = 16;
   private static final int LOOKS = 32;
   private static final double BESIDE = 5.0;
   private static final double IN_VIEW = 0.42;
   private static final int CORNERS = 64;
   private final SliderSetting size = this.add(new SliderSetting("size", "Size", 100.0, 60.0, 200.0, 4.0).suffix(" px"));
   private final SliderSetting blocks = this.add(new SliderSetting("blocks", "Shown area", 128.0, 32.0, 256.0, 16.0).suffix(" blocks"))
      .describe("How much of the world fits on the map from side to side. It ends where your render distance ends.");
   private final EnumSetting<MinimapHud.Shape> shape = this.add(new EnumSetting<>("shape", "Shape", MinimapHud.Shape.SQUARE));
   private final BooleanSetting turning = this.add(new BooleanSetting("turning", "Turn with you", false))
      .describe("What is before you is at the top. Off keeps north there.");
   private final BooleanSetting north = this.add(new BooleanSetting("north", "Mark north", true));
   private final BooleanSetting waypoints = this.add(new BooleanSetting("waypoints", "Waypoints", true))
      .describe("Your points of the Waypoints module, while that is on.");
   private final BooleanSetting background = this.add(new BooleanSetting("background", "Background", true));
   private final ColorSetting backgroundColor = this.add(new ColorSetting("backgroundColor", "Background color", Integer.MIN_VALUE, true))
      .visibleWhen(this.background::get);
   private final BooleanSetting border = this.add(new BooleanSetting("border", "Border", true)).visibleWhen(this.background::get);
   private final ColorSetting borderColor = this.add(new ColorSetting("borderColor", "Border color", -1711276033, true))
      .visibleWhen(() -> this.background.get() && this.border.get());
   private final ColorSetting arrow = this.add(new ColorSetting("arrow", "Arrow color", -1, false));
   private final SurfaceMap map = new SurfaceMap();
   private final SurfaceMap.Columns now = new SurfaceMap.Columns();
   private final int[] differing = new int[256];
   private final int[][] pixels = new int[][]{new int[256]};
   private final int[] palette = new int[C_13378080.f_63384265.length];
   private final MapView view = new MapView(180.0F);
   private C_34399650 world;
   private int texture;
   private int cursor;
   private int looks;
   private long taken;

   MinimapHud() {
      super("minimap", "Minimap", "Show the ground around you from above. Without players, mobs and caves.", false, Anchor.TOP_RIGHT, -0.01F, 0.02F);
   }

   void tick(Minecraft mc) {
      C_42232651 viewer = mc.getRenderViewEntity();
      if (this.isEnabled() && mc.f_26407825 != null && viewer != null) {
         if (this.world != mc.f_26407825 || this.texture == 0) {
            this.world = mc.f_26407825;
            this.begin();
         }

         int reach = (this.reach() + 15) / 16;
         int px = (int)Math.floor(viewer.f_78826675) >> 4;
         int pz = (int)Math.floor(viewer.f_97691941) >> 4;
         int fresh = 0;

         for (int ring = 0; ring <= reach; ring++) {
            for (int z = pz - ring; z <= pz + ring; z++) {
               int step = z != pz - ring && z != pz + ring && ring != 0 ? 2 * ring : 1;

               for (int x = px - ring; x <= px + ring; x += step) {
                  if (!this.map.follows(x, z)) {
                     if (this.map.free(x, z)) {
                        this.upload(x, z);
                     }

                     if (fresh < 8) {
                        C_14917579 chunk = this.world.m_27928573(x, z);
                        if (!chunk.m_44951106()) {
                           fresh++;
                           this.read(chunk);
                           this.map.take(x, z, this.now);
                        }
                     }
                  }
               }
            }
         }

         this.looks = 32;
         this.cursor++;
         this.again(viewer, px, pz, 2, this.cursor);
         this.again(viewer, px, pz, reach, 2 * this.cursor);
         this.again(viewer, px, pz, reach, 2 * this.cursor + 1);
         int painted = 0;

         for (int z = pz - reach; z <= pz + reach; z++) {
            for (int xx = px - reach; xx <= px + reach && painted < 16; xx++) {
               if (this.map.changed(xx, z)) {
                  this.upload(xx, z);
                  painted++;
               }
            }
         }
      } else {
         this.world = null;
      }
   }

   private int reach() {
      return (int)Math.ceil(this.blocks.get() / 2.0 * (this.turning.get() && this.shape.get() == MinimapHud.Shape.SQUARE ? Math.sqrt(2.0) : 1.0)) + 1;
   }

   private void begin() {
      this.map.clear();

      for (int i = 0; i < this.palette.length; i++) {
         this.palette[i] = C_13378080.f_63384265[i] == null ? 0 : C_13378080.f_63384265[i].f_09233878;
      }

      if (this.texture == 0) {
         this.texture = C_88095733.m_92095050();
         C_88095733.m_31360690(this.texture, 512, 512);
      }

      GlStateManager.bindTexture(this.texture);
      C_88095733.m_59643096(new int[][]{new int[262144]}, 512, 512, 0, 0, false, false);
   }

   private void upload(int x, int z) {
      this.map.paint(x, z, this.palette, this.pixels[0]);
      GlStateManager.bindTexture(this.texture);
      C_88095733.m_59643096(this.pixels, 16, 16, (x & 31) * 16, (z & 31) * 16, false, false);
   }

   private void again(C_42232651 viewer, int px, int pz, int reach, int turn) {
      int side = 2 * reach + 1;
      int at = Math.floorMod(turn, side * side);
      int x = px - reach + at % side;
      int z = pz - reach + at / side;
      if (this.map.has(x, z)) {
         C_14917579 chunk = this.world.m_27928573(x, z);
         if (chunk.m_44951106()) {
            this.map.left(x, z);
         } else {
            this.read(chunk);
            int n = this.map.differing(x, z, this.now, this.differing);

            for (int i = 0; i < n && this.looks > 0; i++) {
               int column = this.differing[Math.floorMod(i + this.cursor * 7, n)];
               this.looks--;
               if (this.sees(viewer, (x << 4) + (column & 15) + 0.5, this.now.height[column] + 1.05, (z << 4) + (column >> 4) + 0.5)) {
                  this.map.take(x, z, this.now, column);
                  this.taken++;
               }
            }
         }
      }
   }

   private boolean sees(C_42232651 viewer, double x, double y, double z) {
      C_94584382 eye = new C_94584382(viewer.f_78826675, viewer.f_31030949 + Game.eyes(viewer), viewer.f_97691941);
      C_94584382 way = new C_94584382(x - eye.f_96140729, y - eye.f_95060918, z - eye.f_88390642);
      double away = way.m_31856005();
      return away <= 5.0
         ? true
         : way.m_99608463(viewer.getLook(1.0F)) >= away * 0.42 && this.world.m_39818017(eye, new C_94584382(x, y, z), false, true, false) == null;
   }

   private void read(C_14917579 chunk) {
      C_56057114[] sections = chunk.m_38475086();
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

      for (int i = 0; i < 256; i++) {
         int x = i & 15;
         int z = i >> 4;
         int y = Math.min(255, chunk.getPrecipitationHeight(at.set((chunk.f_61945954 << 4) + x, 0, (chunk.f_46577147 << 4) + z)).getY());
         this.now.color[i] = 0;
         this.now.depth[i] = 0;
         this.now.height[i] = 0;
         if (y >= 0 && flat(state(sections, x, y, z).getBlock().m_80029306())) {
            y++;
         }

         y--;

         while (y >= 0) {
            IBlockState state = state(sections, x, y, z);
            C_81592558 block = state.getBlock();
            C_13378080 color = block == C_53524147.f_11276734 ? C_13378080.f_57996895 : block.getMapColor(state);
            if (color != C_13378080.f_57996895) {
               if (block == C_53524147.f_00815087 && y > 100) {
                  break;
               }

               this.now.color[i] = (byte)color.f_45536788;
               this.now.height[i] = (short)y;
               if (color != C_13378080.f_00332608) {
                  break;
               }

               int depth = 1;

               while (depth < 15 && y - depth >= 0 && state(sections, x, y - depth, z).getBlock().m_80029306() == C_89604096.f_99458234) {
                  depth++;
               }

               this.now.depth[i] = (byte)depth;
               break;
            }

            y--;
         }
      }
   }

   private static IBlockState state(C_56057114[] sections, int x, int y, int z) {
      C_56057114 section = sections[y >> 4];
      return section == null ? C_53524147.f_11276734.getDefaultState() : section.get(x, y & 15, z);
   }

   private static boolean flat(C_89604096 material) {
      return material == C_89604096.f_66199858 || material == C_89604096.f_51926276;
   }

   @Override
   protected void onDisable() {
      this.world = null;
      if (this.texture != 0) {
         C_88095733.m_63913887(this.texture);
         this.texture = 0;
      }
   }

   @Override
   public void update(HudCanvas canvas) {
      this.getElement().setSize(this.size.getFloat(), this.size.getFloat());
   }

   @Override
   public void draw(HudCanvas canvas) {
      Minecraft mc = Minecraft.m_20213497();
      C_42232651 viewer = mc.getRenderViewEntity();
      boolean there = this.world != null && this.world == mc.f_26407825 && viewer != null && this.texture != 0;
      if (there || isEditorPreview()) {
         float partial = ((MinecraftAccessor)mc).aetheris$timer().f_09102819;
         float yaw = viewer == null ? 180.0F : viewer.f_74900774 + (viewer.f_80130373 - viewer.f_74900774) * partial;
         this.view.turn(this.turning.get() ? yaw : 180.0F);
         double x = viewer == null ? 0.0 : viewer.f_59999765 + (viewer.f_78826675 - viewer.f_59999765) * partial;
         double z = viewer == null ? 0.0 : viewer.f_88346412 + (viewer.f_97691941 - viewer.f_88346412) * partial;
         float half = this.size.getFloat() / 2.0F;
         List<WaypointStore.Waypoint> points = there && this.waypoints.get() && Features.WAYPOINTS.isEnabled() ? Features.WAYPOINTS.current(mc) : List.of();
         Runnable paint = () -> this.paint(there, half, x, z, yaw, points, mc);
         if (canvas instanceof HudIcons.Bridge bridge) {
            bridge.gameDraw(paint);
         } else if (canvas instanceof McHudCanvas) {
            paint.run();
         }

         if (this.north.get()) {
            double nx = this.view.pictureX(0.0, -1.0);
            double ny = this.view.pictureY(0.0, -1.0);
            double to = MapView.toEdge(nx, ny, half - 6.0F, this.shape.get() == MinimapHud.Shape.ROUND);
            canvas.drawText(
               "N", (float)(half + nx * to) - canvas.textWidth("N") / 2.0F + 0.5F, (float)(half + ny * to) - canvas.fontHeight() / 2.0F + 1.0F, -1, true
            );
         }
      }
   }

   private void paint(boolean there, float half, double x, double z, float yaw, List<WaypointStore.Waypoint> points, Minecraft mc) {
      boolean round = this.shape.get() == MinimapHud.Shape.ROUND;
      GlStateManager.enableBlend();
      GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
      GlStateManager.disableTexture2D();
      Tessellator t = Tessellator.getInstance();
      WorldRenderer w = t.getWorldRenderer();
      if (this.background.get()) {
         area(t, w, half, round, this.backgroundColor.get());
      }

      double perPixel = this.blocks.get() / (2.0F * half);
      if (there) {
         GlStateManager.enableTexture2D();
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         GlStateManager.bindTexture(this.texture);
         double u = Math.floorMod((long)Math.floor(x), 512L) + x - Math.floor(x);
         double v = Math.floorMod((long)Math.floor(z), 512L) + z - Math.floor(z);
         int corners = round ? 64 : 4;
         w.begin(6, DefaultVertexFormats.POSITION_TEX);

         for (int i = 0; i < corners; i++) {
            double cx = cornerX(i, half, round);
            double cy = cornerY(i, half, round);
            w.pos(half + cx, half + cy, 0.0)
               .tex((u + this.view.worldX(cx, cy) * perPixel) / 512.0, (v + this.view.worldZ(cx, cy) * perPixel) / 512.0)
               .endVertex();
         }

         t.draw();
         GlStateManager.disableTexture2D();
      }

      if (this.background.get() && this.border.get()) {
         ring(t, w, half, round, this.borderColor.get());
      }

      for (WaypointStore.Waypoint p : points) {
         if (p.visible && p.dimension == mc.f_28396371.f_11819711) {
            double dx = p.x + 0.5 - x;
            double dz = p.z + 0.5 - z;
            double sx = this.view.pictureX(dx, dz) / perPixel;
            double sy = this.view.pictureY(dx, dz) / perPixel;
            double to = Math.min(1.0, MapView.toEdge(sx, sy, half - 3.0F, round));
            point(t, w, (float)(half + sx * to), (float)(half + sy * to), to < 1.0 ? 1.0F : 1.75F, 0xFF000000 | p.color);
         }
      }

      double a = Math.toRadians(yaw);
      double ux = this.view.pictureX(-Math.sin(a), Math.cos(a));
      double uy = this.view.pictureY(-Math.sin(a), Math.cos(a));
      arrow(t, w, half, ux, uy, 5.5, -16777216);
      arrow(t, w, half, ux, uy, 4.0, 0xFF000000 | this.arrow.get());
      GlStateManager.enableTexture2D();
      GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
   }

   private static double cornerX(int i, double half, boolean round) {
      return round ? half * Math.cos((-Math.PI * 2) * i / 64.0) : (i != 0 && i != 1 ? half : -half);
   }

   private static double cornerY(int i, double half, boolean round) {
      return round ? half * Math.sin((-Math.PI * 2) * i / 64.0) : (i != 1 && i != 2 ? -half : half);
   }

   private static void area(Tessellator t, WorldRenderer w, float half, boolean round, int color) {
      w.begin(6, DefaultVertexFormats.POSITION_COLOR);

      for (int i = 0; i < (round ? 64 : 4); i++) {
         vertex(w, half + cornerX(i, half, round), half + cornerY(i, half, round), color);
      }

      t.draw();
   }

   private static void ring(Tessellator t, WorldRenderer w, float half, boolean round, int color) {
      int corners = round ? 64 : 4;
      w.begin(7, DefaultVertexFormats.POSITION_COLOR);

      for (int i = 0; i < corners; i++) {
         int next = (i + 1) % corners;
         vertex(w, half + cornerX(i, half, round), half + cornerY(i, half, round), color);
         vertex(w, half + cornerX(next, half, round), half + cornerY(next, half, round), color);
         vertex(w, half + cornerX(next, half - 1.0F, round), half + cornerY(next, half - 1.0F, round), color);
         vertex(w, half + cornerX(i, half - 1.0F, round), half + cornerY(i, half - 1.0F, round), color);
      }

      t.draw();
   }

   private static void point(Tessellator t, WorldRenderer w, float x, float y, float r, int color) {
      w.begin(7, DefaultVertexFormats.POSITION_COLOR);

      for (int i = 0; i < 2; i++) {
         float s = i == 0 ? r + 0.75F : r;
         int c = i == 0 ? -16777216 : color;
         vertex(w, x - s, y - s, c);
         vertex(w, x - s, y + s, c);
         vertex(w, x + s, y + s, c);
         vertex(w, x + s, y - s, c);
      }

      t.draw();
   }

   private static void arrow(Tessellator t, WorldRenderer w, float half, double ux, double uy, double s, int color) {
      double rx = -uy;
      w.begin(7, DefaultVertexFormats.POSITION_COLOR);
      vertex(w, half + ux * s, half + uy * s, color);
      vertex(w, half - ux * s * 0.8 - rx * s * 0.7, half - uy * s * 0.8 - ux * s * 0.7, color);
      vertex(w, half - ux * s * 0.35, half - uy * s * 0.35, color);
      vertex(w, half - ux * s * 0.8 + rx * s * 0.7, half - uy * s * 0.8 + ux * s * 0.7, color);
      t.draw();
   }

   private static void vertex(WorldRenderer w, double x, double y, int c) {
      w.pos(x, y, 0.0).color(c >> 16 & 0xFF, c >> 8 & 0xFF, c & 0xFF, c >>> 24).endVertex();
   }

   public int shown(int x, int z) {
      return this.map.color(x, z);
   }

   public long taken() {
      return this.taken;
   }

   private static enum Shape {
      SQUARE("Square"),
      ROUND("Round");

      final String label;

      private Shape(String label) {
         this.label = label;
      }

      @Override
      public String toString() {
         return this.label;
      }
   }
}
