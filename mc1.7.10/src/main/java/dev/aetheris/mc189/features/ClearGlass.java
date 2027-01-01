package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.BooleanSetting;
import dev.aetheris.core.setting.ColorSetting;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.game.Game;
import java.awt.image.BufferedImage;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_88095733;

public final class ClearGlass extends Module {
   public final ColorSetting frame = this.add(new ColorSetting("frame", "Frame color", -1, false).fixed());
   public final BooleanSetting stained = this.add(new BooleanSetting("stained", "Stained glass", true)).describe("Its frame keeps the color of the glass.");
   private ClearGlass.State shown = ClearGlass.State.GAME;
   private int smaller;

   public ClearGlass() {
      super("clearglass", "Clear Glass", "Show only the frame of glass, without the streaks and the color inside.", Category.VISUAL, false);
   }

   public void stitched(C_83717615 map, int mipmapLevels) {
      Minecraft mc = Minecraft.m_20213497();
      if (map == mc.m_62864302()) {
         this.smaller = mipmapLevels;
         this.shown = ClearGlass.State.GAME;
         this.tick(mc);
      }
   }

   public void tick(Minecraft mc) {
      ClearGlass.State wanted = this.isEnabled() ? new ClearGlass.State(true, this.frame.get() | 0xFF000000, this.stained.get()) : ClearGlass.State.GAME;
      C_83717615 map = mc.m_62864302();
      if (!wanted.equals(this.shown) && map != null) {
         GlStateManager.bindTexture(map.m_94041999());
         int changed = 0;
         if (wanted.plain != this.shown.plain || wanted.frame != this.shown.frame) {
            changed += this.put(mc, map, "blocks/glass", wanted.plain, wanted.frame);
         }

         if (wanted.stained != this.shown.stained) {
            for (EnumDyeColor color : EnumDyeColor.values()) {
               changed += this.put(mc, map, "blocks/glass_" + color.getName(), wanted.stained, 0);
            }
         }

         AetherisClient.LOGGER.info("[glass] {}: {} pictures changed", wanted.plain ? "only the frame" : "as in the resource packs", changed);
         this.shown = wanted;
      }
   }

   private int put(Minecraft mc, C_83717615 map, String name, boolean clear, int frame) {
      C_74688326 sprite = map.m_09307214("minecraft:" + name);
      if (sprite != map.getMissingSprite() && !sprite.m_11365928()) {
         int width = sprite.m_84112139();
         int height = sprite.m_32165798();
         int[] pixels = sprite.m_81249561() > 0 ? sprite.m_47634537(0)[0] : read(mc, name, width, height);
         if (pixels == null) {
            return 0;
         } else {
            int[][] levels = new int[this.smaller + 1][];
            levels[0] = clear ? frameOnly(pixels, width, height, frame) : pixels;
            levels = C_88095733.m_28907107(this.smaller, width, levels);
            C_88095733.m_59643096(levels, width, height, sprite.m_13377709(), sprite.m_57418196(), false, false);
            return 1;
         }
      } else {
         return 0;
      }
   }

   private static int[] read(Minecraft mc, String name, int width, int height) {
      try {
         BufferedImage image = Game.image(mc.m_11332062().m_47960211(new C_22168528("textures/" + name + ".png")).m_96038928());
         if (image.getWidth() == width && image.getHeight() == height) {
            return image.getRGB(0, 0, width, height, null, 0, width);
         }
      } catch (IOException var5) {
         AetherisClient.LOGGER.warn("[glass] {} stays as it is: {}", name, var5.toString());
      }

      return null;
   }

   static int[] frameOnly(int[] pixels, int width, int height, int color) {
      int[] out = new int[pixels.length];
      int edge = Math.max(1, Math.min(width, height) / 16);

      for (int y = 0; y < height; y++) {
         for (int x = 0; x < width; x++) {
            if (x < edge || y < edge || x >= width - edge || y >= height - edge) {
               out[y * width + x] = color != 0 ? color : pixels[y * width + x];
            }
         }
      }

      return out;
   }

   private record State(boolean plain, int frame, boolean stained) {
      static final ClearGlass.State GAME = new ClearGlass.State(false, 0, false);
   }
}
