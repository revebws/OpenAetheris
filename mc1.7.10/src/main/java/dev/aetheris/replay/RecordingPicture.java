package dev.aetheris.replay;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import javax.imageio.ImageIO;

public final class RecordingPicture {
   public static final String FILE = "preview.png";
   static final int WIDTH = 800;

   private RecordingPicture() {
   }

   public static void write(File dir, byte[] rgba, int w, int h, boolean upsideDown) throws IOException {
      Path to = dir.toPath().resolve("preview.png");
      Path next = dir.toPath().resolve("preview.png.part");

      try {
         try (OutputStream out = Files.newOutputStream(next)) {
            if (!ImageIO.write(smaller(rgba, w, h, upsideDown), "png", out)) {
               throw new IOException("no PNG writer");
            }
         }

         Files.move(next, to, StandardCopyOption.REPLACE_EXISTING);
      } finally {
         Files.deleteIfExists(next);
      }
   }

   static BufferedImage smaller(byte[] rgba, int w, int h, boolean upsideDown) {
      if (w >= 1 && h >= 1 && rgba.length >= (long)w * h * 4L) {
         int tw = Math.min(w, 800);
         int th = Math.max(1, Math.min(h, (int)Math.round((double)h * tw / w)));
         BufferedImage out = new BufferedImage(tw, th, 1);
         int[] row = new int[tw];

         for (int y = 0; y < th; y++) {
            int y0 = (int)((long)y * h / th);
            int y1 = Math.max(y0 + 1, (int)((long)(y + 1) * h / th));

            for (int x = 0; x < tw; x++) {
               int x0 = (int)((long)x * w / tw);
               int x1 = Math.max(x0 + 1, (int)((long)(x + 1) * w / tw));
               int r = 0;
               int g = 0;
               int b = 0;

               for (int sy = y0; sy < y1; sy++) {
                  int at = ((upsideDown ? h - 1 - sy : sy) * w + x0) * 4;

                  for (int sx = x0; sx < x1; at += 4) {
                     r += rgba[at] & 255;
                     g += rgba[at + 1] & 255;
                     b += rgba[at + 2] & 255;
                     sx++;
                  }
               }

               int n = (y1 - y0) * (x1 - x0);
               row[x] = (r + n / 2) / n << 16 | (g + n / 2) / n << 8 | (b + n / 2) / n;
            }

            out.setRGB(0, y, tw, 1, row, 0, tw);
         }

         return out;
      } else {
         throw new IllegalArgumentException("no picture: " + w + " x " + h + ", " + rgba.length + " bytes");
      }
   }
}
