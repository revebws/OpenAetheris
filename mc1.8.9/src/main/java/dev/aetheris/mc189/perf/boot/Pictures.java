package dev.aetheris.mc189.perf.boot;

import java.awt.color.ColorSpace;
import java.awt.image.BufferedImage;
import java.awt.image.ComponentSampleModel;
import java.awt.image.DataBufferByte;
import java.util.Arrays;
import java.util.concurrent.atomic.AtomicInteger;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class Pictures {
   public static final boolean CHECK = Boolean.getBoolean("aetheris.pictures.check");
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final AtomicInteger checked = new AtomicInteger();
   private static final float[] LINEAR = new float[256];
   private static final int[] SAME = new int[256];

   private Pictures() {
   }

   public static int[][] mipmaps(int levels, int width, int[][] data) {
      int[][] all = new int[levels + 1][];
      all[0] = data[0];
      if (levels <= 0) {
         return all;
      } else {
         boolean holes = false;

         for (int i = 0; i < data.length && !holes; i++) {
            holes = data[0][i] >>> 24 == 0;
         }

         for (int l = 1; l <= levels; l++) {
            all[l] = data[l] != null ? data[l] : half(all[l - 1], width >> l, holes);
         }

         return all;
      }
   }

   private static int[] half(int[] from, int w, boolean holes) {
      int[] to = new int[from.length >> 2];
      int h = to.length / w;
      int row = 2 * w;

      for (int y = 0; y < h; y++) {
         int x = 0;
         int i = 2 * y * row;

         for (int o = y * w; x < w; o++) {
            int a = from[i];
            int b = from[i + 1];
            int c = from[i + row];
            int d = from[i + 1 + row];
            to[o] = holes ? withHoles(a, b, c, d) : solid(a, b, c, d);
            x++;
            i += 2;
         }
      }

      return to;
   }

   private static int solid(int a, int b, int c, int d) {
      return mean(a, b, c, d, 24) << 24 | mean(a, b, c, d, 16) << 16 | mean(a, b, c, d, 8) << 8 | mean(a, b, c, d, 0);
   }

   private static int mean(int a, int b, int c, int d, int shift) {
      int p = a >>> shift & 0xFF;
      int q = b >>> shift & 0xFF;
      int r = c >>> shift & 0xFF;
      int s = d >>> shift & 0xFF;
      return p == q && q == r && r == s ? SAME[p] : back(LINEAR[p] + LINEAR[q] + LINEAR[r] + LINEAR[s]);
   }

   private static int back(float sum) {
      return (int)((float)Math.pow(sum * 0.25, 0.45454545454545453) * 255.0);
   }

   private static int withHoles(int a, int b, int c, int d) {
      if ((a >>> 24 | b >>> 24 | c >>> 24 | d >>> 24) == 0) {
         return 0;
      } else {
         int alpha = share(a, b, c, d, 24);
         return (alpha < 96 ? 0 : alpha) << 24 | share(a, b, c, d, 16) << 16 | share(a, b, c, d, 8) << 8 | share(a, b, c, d, 0);
      }
   }

   private static int share(int a, int b, int c, int d, int shift) {
      float sum = 0.0F;
      if (a >>> 24 != 0) {
         sum += LINEAR[a >>> shift & 0xFF];
      }

      if (b >>> 24 != 0) {
         sum += LINEAR[b >>> shift & 0xFF];
      }

      if (c >>> 24 != 0) {
         sum += LINEAR[c >>> shift & 0xFF];
      }

      if (d >>> 24 != 0) {
         sum += LINEAR[d >>> shift & 0xFF];
      }

      return (int)(Math.pow(sum / 4.0F, 0.45454545454545453) * 255.0);
   }

   public static boolean argb(BufferedImage image, int x, int y, int w, int h, int[] to, int at, int row) {
      int type = image.getType();
      boolean alpha = type == 6;
      if ((alpha || type == 5)
         && to != null
         && w > 0
         && h > 0
         && at >= 0
         && row >= w
         && x >= 0
         && y >= 0
         && x <= image.getWidth() - w
         && y <= image.getHeight() - h
         && at + (long)(h - 1) * row + w <= to.length
         && image.getColorModel().getColorSpace() == ColorSpace.getInstance(1000)
         && image.getRaster().getSampleModel() instanceof ComponentSampleModel m
         && image.getRaster().getDataBuffer() instanceof DataBufferByte bytes
         && bytes.getNumBanks() == 1) {
         byte[] from = bytes.getData();
         int[] offsets = m.getBandOffsets();
         int base = bytes.getOffset()
            - image.getRaster().getSampleModelTranslateX() * m.getPixelStride()
            - image.getRaster().getSampleModelTranslateY() * m.getScanlineStride();
         int red = offsets[0];
         int green = offsets[1];
         int blue = offsets[2];
         int opacity = alpha ? offsets[3] : 0;
         int step = m.getPixelStride();

         for (int j = 0; j < h; j++) {
            int i = base + (y + j) * m.getScanlineStride() + x * step;
            int o = at + j * row;

            for (int k = 0; k < w; o++) {
               to[o] = (alpha ? from[i + opacity] << 24 : -16777216) | (from[i + red] & 255) << 16 | (from[i + green] & 255) << 8 | from[i + blue] & 255;
               k++;
               i += step;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   public static void compare(String opt, int[][] game, int[][] ours) {
      int n = checked.incrementAndGet();
      if (!Arrays.deepEquals(game, ours)) {
         LOGGER.error("[{}] picture {} differs from the game's", opt, n);
      } else if (n % 500 == 0) {
         LOGGER.info("[pictures] {} compared", n);
      }
   }

   static {
      for (int i = 0; i < 256; i++) {
         LINEAR[i] = (float)Math.pow(i / 255.0F, 2.2);
      }

      for (int i = 0; i < 256; i++) {
         float f = LINEAR[i];
         SAME[i] = back(f + f + f + f);
      }
   }
}
