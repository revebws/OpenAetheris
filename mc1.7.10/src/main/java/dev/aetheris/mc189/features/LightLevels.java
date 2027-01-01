package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.core.setting.Setting;
import dev.aetheris.core.setting.SliderSetting;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.module.LightNumbers;
import java.util.Arrays;
import net.minecraft.block.state.IBlockState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_19265696;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45510667;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_82146372;
import net.minecraft.util.BlockPos;
import org.lwjgl.opengl.GL11;

public final class LightLevels extends Module {
   private static final C_22168528 LETTERS = new C_22168528("textures/font/ascii.png");
   private static final int PARTS = 4;
   private static final int UP_AND_DOWN = 16;
   public final SliderSetting range = this.add(new SliderSetting("range", "Range", 16.0, 8.0, 32.0, 4.0).suffix(" blocks"));
   public final SliderSetting darkUpTo = this.add(new SliderSetting("darkUpTo", "Dark up to", 7.0, 0.0, 14.0, 1.0))
      .describe("Monsters appear at light level 7 and below. Newer versions of the game have 0 here.");
   public final ColorSetting dark = this.add(new ColorSetting("dark", "Dark color", -43691, true));
   public final BooleanSetting frames = this.add(new BooleanSetting("frames", "Frame dark blocks", true));
   public final BooleanSetting showLit = this.add(new BooleanSetting("showLit", "Numbers on lit blocks", true));
   public final ColorSetting lit = this.add(new ColorSetting("lit", "Lit color", -11141291, true)).visibleWhen(this.showLit::get);
   private final int[][] parts = new int[4][0];
   private final int[] counts = new int[4];
   private int[] found = new int[0];
   private C_34399650 world;
   private boolean changed;
   private int turn;
   private int[] digits = new int[0];
   private int[] lines = new int[0];
   private BlockPos origin = BlockPos.ORIGIN;
   private int side;

   public LightLevels() {
      super("lightlevels", "Light Level Overlay", "Show the light level on the blocks around you, dark ones in red.", Category.VISUAL, false);

      for (Setting<?> s : this.getSettings()) {
         s.observe(() -> this.changed = true);
      }
   }

   public void tick(Minecraft mc) {
      C_42232651 viewer = mc.getRenderViewEntity();
      if (this.isEnabled() && mc.f_26407825 != null && viewer != null) {
         if (this.world != mc.f_26407825) {
            this.forget();
            this.world = mc.f_26407825;

            for (int i = 1; i < 4; i++) {
               this.look(viewer, i);
            }
         }

         this.turn = (this.turn + 1) % 4;
         this.look(viewer, this.turn);
         int facing = C_45510667.m_80489169(viewer.f_80130373 / 90.0 + 0.5) & 3;
         if (this.changed || facing != this.side) {
            this.changed = false;
            this.side = facing;
            this.build(mc, new BlockPos(viewer));
         }
      } else {
         this.forget();
      }
   }

   private void forget() {
      if (this.world != null) {
         this.world = null;
         Arrays.fill(this.counts, 0);
         Arrays.fill(this.parts, new int[0]);
         this.found = this.digits = this.lines = new int[0];
      }
   }

   private void look(C_42232651 viewer, int part) {
      int r = this.range.getInt();
      int px = C_45510667.m_80489169(viewer.f_78826675);
      int py = C_45510667.m_80489169(viewer.f_31030949 - Game.overFeet(viewer));
      int pz = C_45510667.m_80489169(viewer.f_97691941);
      int top = Math.min(255, py + Math.min(r, 16));
      int bottom = Math.max(1, py - Math.min(r, 16));
      int n = 0;
      BlockPos.MutableBlockPos at = new BlockPos.MutableBlockPos();

      for (int x = px - r; x <= px + r; x++) {
         if ((x & 3) == part) {
            for (int z = pz - r; z <= pz + r; z++) {
               C_14917579 chunk = this.world.m_27928573(x >> 4, z >> 4);
               if (chunk.m_44951106()) {
                  z |= 15;
               } else {
                  n = this.column(chunk.m_38475086(), x, z, bottom, top, at, n);
               }
            }
         }
      }

      if (n != this.counts[part] || !Arrays.equals(this.found, 0, n, this.parts[part], 0, n)) {
         this.parts[part] = Arrays.copyOf(this.found, n);
         this.counts[part] = n;
         this.changed = true;
      }
   }

   private int column(C_56057114[] sections, int x, int z, int bottom, int top, BlockPos.MutableBlockPos at, int n) {
      boolean roomAbove = top == 255 || free(state(sections, x, top + 1, z).getBlock());
      IBlockState here = state(sections, x, top, z);

      for (int y = top; y >= bottom; y--) {
         IBlockState below = state(sections, x, y - 1, z);
         C_81592558 block = here.getBlock();
         boolean room = free(block);
         if (room
            && roomAbove
            && !block.m_80029306().m_50164437()
            && below.getBlock() != C_53524147.f_11276734
            && below.getBlock() != C_53524147.f_00815087
            && !Game.barrier(below.getBlock())
            && Game.solidTop(this.world, at.set(x, y - 1, z))) {
            if (n + 4 > this.found.length) {
               this.found = Arrays.copyOf(this.found, Math.max(1024, this.found.length * 2));
            }

            this.found[n++] = x;
            this.found[n++] = y * 16 + covered(here);
            this.found[n++] = z;
            C_56057114 section = sections[y >> 4];
            this.found[n++] = section == null ? 0 : section.m_76538626(x & 15, y & 15, z & 15);
         }

         roomAbove = room;
         here = below;
      }

      return n;
   }

   private static IBlockState state(C_56057114[] sections, int x, int y, int z) {
      C_56057114 section = sections[y >> 4];
      return section == null ? C_53524147.f_11276734.getDefaultState() : section.get(x & 15, y & 15, z & 15);
   }

   private static boolean free(C_81592558 block) {
      return !block.m_64429939();
   }

   private static int covered(IBlockState state) {
      return state.getBlock() instanceof C_19265696 ? Game.snowLayers(state) * 2 : (state.getBlock() instanceof C_82146372 ? 1 : 0);
   }

   private void build(Minecraft mc, BlockPos around) {
      this.origin = around;
      int blocks = 0;

      for (int n : this.counts) {
         blocks += n / 4;
      }

      int[] cells = new int[blocks * 4];
      int n = 0;

      for (int i = 0; i < 4; i++) {
         System.arraycopy(this.parts[i], 0, cells, n, this.counts[i]);
         n += this.counts[i];
      }

      int[] widths = new int[10];

      for (int i = 0; i < 10; i++) {
         widths[i] = mc.m_51603172() ? 6 : Math.max(2, Math.min(8, mc.f_21497584.m_11668766((char)(48 + i))));
      }

      int limit = this.darkUpTo.getInt();
      int[] out = new int[LightNumbers.digitRoom(blocks)];
      this.digits = Arrays.copyOf(
         out,
         LightNumbers.digits(
            cells,
            blocks,
            this.origin.getX(),
            this.origin.getY(),
            this.origin.getZ(),
            this.side,
            widths,
            limit,
            this.dark.get(),
            this.showLit.get() ? this.lit.get() : 0,
            out
         )
      );
      out = new int[LightNumbers.frameRoom(blocks)];
      this.lines = !this.frames.get()
         ? new int[0]
         : Arrays.copyOf(out, LightNumbers.frames(cells, blocks, this.origin.getX(), this.origin.getY(), this.origin.getZ(), limit, this.dark.get(), out));
   }

   public void render(Minecraft mc) {
      if (this.isEnabled() && this.world == mc.f_26407825 && this.digits.length + this.lines.length != 0) {
         C_32232284 rm = mc.getRenderManager();
         GlStateManager.pushMatrix();
         GlStateManager.translate(this.origin.getX() - rm.f_38088493, this.origin.getY() - rm.f_85335818, this.origin.getZ() - rm.f_51446732);
         GlStateManager.disableLighting();
         GlStateManager.enableBlend();
         GlStateManager.tryBlendFuncSeparate(770, 771, 1, 0);
         GlStateManager.depthMask(false);
         GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
         Tessellator t = Tessellator.getInstance();
         WorldRenderer w = t.getWorldRenderer();
         if (this.digits.length > 0) {
            mc.m_65924382().m_69671809(LETTERS);
            w.begin(7, DefaultVertexFormats.POSITION_TEX_COLOR);
            w.addVertexData(this.digits);
            t.draw();
         }

         if (this.lines.length > 0) {
            GlStateManager.disableTexture2D();
            GL11.glLineWidth(1.5F);
            w.begin(1, DefaultVertexFormats.POSITION_COLOR);
            w.addVertexData(this.lines);
            t.draw();
            GL11.glLineWidth(2.0F);
            GlStateManager.enableTexture2D();
         }

         GlStateManager.depthMask(true);
         GlStateManager.disableBlend();
         GlStateManager.popMatrix();
      }
   }

   public int shown(BlockPos at) {
      for (int i = 0; i < 4; i++) {
         for (int k = 0; k < this.counts[i]; k += 4) {
            if (this.parts[i][k] == at.getX() && this.parts[i][k + 1] >> 4 == at.getY() && this.parts[i][k + 2] == at.getZ()) {
               return this.parts[i][k + 3];
            }
         }
      }

      return -1;
   }
}
