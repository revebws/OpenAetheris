package dev.aetheris.mc189.screenshot;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.MenuTextures;
import dev.aetheris.screenshot.Shots;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;
import javax.imageio.ImageReadParam;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_66554568;

public final class Thumbnails {
   private static final ExecutorService READER = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Aetheris screenshot pictures");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private static final int WAITING = 2;
   private static final int KEPT = 48;
   private static final long IN_USE = 500000000L;
   private final MenuTextures textures = new MenuTextures();
   private final Map<File, Thumbnails.Picture> pictures = new HashMap<>();
   private int maxWidth;
   private int maxHeight;
   private int waiting;
   private boolean closed;

   public void size(int width, int height) {
      if (width != this.maxWidth || height != this.maxHeight) {
         this.maxWidth = width;
         this.maxHeight = height;
         List<Thumbnails.Picture> old = List.copyOf(this.pictures.values());
         this.pictures.clear();
         this.freeLater(old);
      }
   }

   public Thumbnails.Picture get(File file) {
      long now = System.nanoTime();
      Thumbnails.Picture picture = this.pictures.get(file);
      if (picture == null && this.waiting < 2 && !this.closed) {
         if (this.pictures.size() >= 48) {
            this.pictures
               .entrySet()
               .stream()
               .filter(e -> !e.getValue().loading && now - e.getValue().used > 500000000L)
               .min(Comparator.comparingLong(e -> e.getValue().used))
               .ifPresent(e -> this.forget(e.getKey()));
         }

         picture = new Thumbnails.Picture();
         this.pictures.put(file, picture);
         this.read(file, picture);
      }

      if (picture != null) {
         picture.used = now;
      }

      return picture;
   }

   private void read(File file, Thumbnails.Picture into) {
      int roomX = this.maxWidth;
      int roomY = this.maxHeight;
      this.waiting++;
      READER.execute(() -> {
         BufferedImage small = null;

         try {
            small = small(file, roomX, roomY);
         } catch (RuntimeException | OutOfMemoryError | IOException var7) {
            AetherisClient.LOGGER.warn("Could not read screenshot {}: {}", file.getName(), var7.toString());
         }

         BufferedImage image = small;
         Minecraft.m_20213497().m_78135006(() -> {
            this.waiting--;
            into.loading = false;
            if (image != null && !this.closed && this.pictures.get(file) == into) {
               into.width = image.getWidth();
               into.height = image.getHeight();
               into.texture = this.textures.upload(image);
            }
         });
      });
   }

   static BufferedImage small(File file, int maxWidth, int maxHeight) throws IOException {
      BufferedImage var15;
      try (ImageInputStream in = ImageIO.createImageInputStream(file)) {
         Iterator<ImageReader> readers = in == null ? null : ImageIO.getImageReaders(in);
         if (readers == null || !readers.hasNext()) {
            throw new IOException("not an image");
         }

         ImageReader reader = readers.next();

         try {
            reader.setInput(in, true, true);
            int width = reader.getWidth(0);
            int height = reader.getHeight(0);
            int[] size = Shots.fit(width, height, maxWidth, maxHeight);
            int step = Math.max(1, Math.min(width / (size[0] * 2), height / (size[1] * 2)));
            ImageReadParam every = reader.getDefaultReadParam();
            every.setSourceSubsampling(step, step, 0, 0);
            BufferedImage read = reader.read(0, every);
            int w = read.getWidth();
            int[] pixels = read.getRGB(0, 0, w, read.getHeight(), null, 0, w);
            BufferedImage out = new BufferedImage(size[0], size[1], 2);
            out.setRGB(0, 0, size[0], size[1], Shots.shrink(w, read.getHeight(), (x, y) -> pixels[y * w + x], size[0], size[1]), 0, size[0]);
            var15 = out;
         } finally {
            reader.dispose();
         }
      }

      return var15;
   }

   public void forget(File file) {
      Thumbnails.Picture picture = this.pictures.remove(file);
      if (picture != null) {
         this.freeLater(List.of(picture));
      }
   }

   public int ready() {
      return (int)this.pictures.values().stream().filter(p -> p.texture != null).count();
   }

   public void close() {
      this.closed = true;
      this.freeLater(List.copyOf(this.pictures.values()));
   }

   private void freeLater(List<Thumbnails.Picture> gone) {
      if (!gone.isEmpty()) {
         CompletableFuture.delayedExecutor(500000000L, TimeUnit.NANOSECONDS, r -> Minecraft.m_20213497().m_78135006(r)).execute(() -> {
            for (Thumbnails.Picture picture : gone) {
               this.textures.free(picture.texture);
               picture.texture = null;
            }
         });
      }
   }

   public static final class Picture {
      private C_66554568 texture;
      private int width;
      private int height;
      private boolean loading = true;
      private long used;

      public int texture() {
         return MenuTextures.glTex(this.texture);
      }

      public boolean loading() {
         return this.loading;
      }

      public int width() {
         return this.width;
      }

      public int height() {
         return this.height;
      }
   }
}
