package dev.aetheris.mc189.arc;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_88095733;

final class TileAtlas {
   static final int NORMAL = 0;
   static final int NORMAL_DOUBLE = 1;
   static final int TRAPPED = 2;
   static final int TRAPPED_DOUBLE = 3;
   static final int CHRISTMAS = 4;
   static final int CHRISTMAS_DOUBLE = 5;
   static final int ENDER = 6;
   static final int SIGN = 7;
   static final int FONT = 8;
   static final int SKELETON = 9;
   static final int WITHER = 10;
   static final int ZOMBIE = 11;
   static final int CREEPER = 12;
   static final int WHITE = 13;
   static final int COUNT = 14;
   private static final String[] PATHS = new String[]{
      "textures/entity/chest/normal.png",
      "textures/entity/chest/normal_double.png",
      "textures/entity/chest/trapped.png",
      "textures/entity/chest/trapped_double.png",
      "textures/entity/chest/christmas.png",
      "textures/entity/chest/christmas_double.png",
      "textures/entity/chest/ender.png",
      "textures/entity/sign.png",
      null,
      "textures/entity/skeleton/skeleton.png",
      "textures/entity/skeleton/wither_skeleton.png",
      "textures/entity/zombie/zombie.png",
      "textures/entity/creeper/creeper.png",
      null
   };
   private static final int MIN_WIDTH = 512;
   final int generation;
   final int width;
   final int height;
   private final int[] rect;
   int[] argb;

   private TileAtlas(int generation, int width, int height, int[] rect, int[] argb) {
      this.generation = generation;
      this.width = width;
      this.height = height;
      this.rect = rect;
      this.argb = argb;
   }

   float u(int region, float nu) {
      return (this.rect[region * 4] + nu * this.rect[region * 4 + 2]) / this.width;
   }

   float v(int region, float nv) {
      return (this.rect[region * 4 + 1] + nv * this.rect[region * 4 + 3]) / this.height;
   }

   static TileAtlas load(C_52500310 manager, C_22168528 fontTexture, int generation) throws IOException {
      int[][] px = new int[14][];
      int[] w = new int[14];
      int[] h = new int[14];

      for (int r = 0; r < 14; r++) {
         if (r == 13) {
            px[r] = new int[]{-1};
            w[r] = 1;
            h[r] = 1;
         } else {
            C_22168528 loc = r == 8 ? fontTexture : new C_22168528(PATHS[r]);

            try (InputStream in = manager.m_47960211(loc).m_96038928()) {
               BufferedImage img = C_88095733.m_44042584(in);
               w[r] = img.getWidth();
               h[r] = img.getHeight();
               px[r] = img.getRGB(0, 0, w[r], h[r], null, 0, w[r]);
            }
         }
      }

      Integer[] order = new Integer[14];
      int atlasW = 512;

      for (int rx = 0; rx < 14; rx++) {
         order[rx] = rx;
         atlasW = Math.max(atlasW, w[rx] + 2);
      }

      Arrays.sort(order, (a, b) -> Integer.compare(h[b], h[a]));
      int[] rect = new int[56];
      int x = 0;
      int y = 0;
      int shelf = 0;

      for (int i = 0; i < 14; i++) {
         int rx = order[i];
         int cw = w[rx] + 2;
         int ch = h[rx] + 2;
         if (x + cw > atlasW) {
            x = 0;
            y += shelf;
            shelf = 0;
         }

         rect[rx * 4] = x + 1;
         rect[rx * 4 + 1] = y + 1;
         rect[rx * 4 + 2] = w[rx];
         rect[rx * 4 + 3] = h[rx];
         x += cw;
         shelf = Math.max(shelf, ch);
      }

      int atlasH = y + shelf;
      int[] out = new int[atlasW * atlasH];

      for (int rx = 0; rx < 14; rx++) {
         int x0 = rect[rx * 4] - 1;
         int y0 = rect[rx * 4 + 1] - 1;
         int iw = w[rx];
         int ih = h[rx];
         int[] src = px[rx];

         for (int cy = 0; cy < ih + 2; cy++) {
            int sy = Math.floorMod(cy - 1, ih);
            int row = (y0 + cy) * atlasW + x0;

            for (int cx = 0; cx < iw + 2; cx++) {
               out[row + cx] = src[sy * iw + Math.floorMod(cx - 1, iw)];
            }
         }
      }

      return new TileAtlas(generation, atlasW, atlasH, rect, out);
   }
}
