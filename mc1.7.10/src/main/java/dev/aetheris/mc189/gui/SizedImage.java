package dev.aetheris.mc189.gui;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Iterator;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import javax.imageio.stream.MemoryCacheImageInputStream;

public final class SizedImage {
   private static final int WIDTH = 64;

   private SizedImage() {
   }

   public static BufferedImage read(InputStream in, int... heights) throws IOException {
      try {
         Object var22;
         try (ImageInputStream data = new MemoryCacheImageInputStream(in)) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(data);
            if (!readers.hasNext()) {
               return null;
            }

            ImageReader reader = readers.next();

            try {
               reader.setInput(data, true, true);
               if (reader.getWidth(0) != 64) {
                  return null;
               }

               int height = reader.getHeight(0);

               for (int h : heights) {
                  if (h == height) {
                     return reader.read(0);
                  }
               }

               var22 = null;
            } finally {
               reader.dispose();
            }
         }

         return (BufferedImage)var22;
      } catch (OutOfMemoryError var19) {
         throw new IOException("the image asks for too much memory", var19);
      }
   }
}
