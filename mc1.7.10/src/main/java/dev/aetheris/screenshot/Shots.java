package dev.aetheris.screenshot;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileVisitOption;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.List;
import java.util.Locale;

public final class Shots {
   public static final String QUESTION = "Delete this picture?";
   public static final String YES = "Delete";
   public static final String NO = "Keep";

   private Shots() {
   }

   public static List<Shots.Shot> list(Path folder) throws IOException {
      final List<Shots.Shot> out = new ArrayList<>();
      if (Files.isDirectory(folder)) {
         Files.walkFileTree(folder, EnumSet.noneOf(FileVisitOption.class), 1, new SimpleFileVisitor<Path>() {
            public FileVisitResult visitFile(Path file, BasicFileAttributes attributes) {
               if (attributes.isRegularFile() && file.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png")) {
                  out.add(new Shots.Shot(file.toFile(), attributes.lastModifiedTime().toMillis()));
               }

               return FileVisitResult.CONTINUE;
            }

            public FileVisitResult visitFileFailed(Path file, IOException e) {
               return FileVisitResult.CONTINUE;
            }
         });
      }

      out.sort(Comparator.comparingLong(Shots.Shot::modified).reversed().thenComparing(s -> s.file.getName()));
      return out;
   }

   public static int[] fit(int width, int height, int maxWidth, int maxHeight) {
      double scale = Math.min(1.0, Math.min((double)maxWidth / width, (double)maxHeight / height));
      return new int[]{Math.max(1, (int)Math.round(width * scale)), Math.max(1, (int)Math.round(height * scale))};
   }

   public static int[] shrink(int width, int height, Shots.Pixels pixels, int toWidth, int toHeight) {
      int[] out = new int[toWidth * toHeight];

      for (int y = 0; y < toHeight; y++) {
         int y0 = (int)((long)y * height / toHeight);
         int y1 = Math.max(y0 + 1, (int)((long)(y + 1) * height / toHeight));

         for (int x = 0; x < toWidth; x++) {
            int x0 = (int)((long)x * width / toWidth);
            int x1 = Math.max(x0 + 1, (int)((long)(x + 1) * width / toWidth));
            long r = 0L;
            long g = 0L;
            long b = 0L;

            for (int sy = y0; sy < y1; sy++) {
               for (int sx = x0; sx < x1; sx++) {
                  int argb = pixels.at(sx, sy);
                  r += argb >> 16 & 0xFF;
                  g += argb >> 8 & 0xFF;
                  b += argb & 0xFF;
               }
            }

            int n = (y1 - y0) * (x1 - x0);
            out[y * toWidth + x] = 0xFF000000 | (int)((r + n / 2) / n) << 16 | (int)((g + n / 2) / n) << 8 | (int)((b + n / 2) / n);
         }
      }

      return out;
   }

   public interface Pixels {
      int at(int var1, int var2);
   }

   public record Shot(File file, long modified) {
   }
}
