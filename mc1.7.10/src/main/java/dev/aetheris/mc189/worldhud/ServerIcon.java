package dev.aetheris.mc189.worldhud;

import dev.aetheris.hud.HudCanvas;
import dev.aetheris.hud.IconPixels;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.gui.SizedImage;
import dev.aetheris.mc189.hud.HudIcons;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;
import java.util.Objects;
import net.minecraft.unmapped.C_66554568;

final class ServerIcon {
   private static final int SIDE = 64;
   private C_66554568 texture;
   private int pixels;
   private String data;
   private int[] picture;

   void draw(HudCanvas canvas, String data, float x, float y, float size, float scale, int color) {
      if (!Objects.equals(data, this.data)) {
         this.data = data;
         this.picture = data == null ? null : read(data);
         this.free();
      }

      int n = Math.max(1, Math.min(256, Math.round(HudIcons.pixels(size * scale))));
      if (this.texture == null || n != this.pixels) {
         this.free();
         this.pixels = n;
         BufferedImage image = new BufferedImage(n, n, 2);
         image.setRGB(0, 0, n, n, this.picture == null ? IconPixels.server(n) : IconPixels.fit(this.picture, 64, n), 0, n);
         this.texture = new C_66554568(image);
      }

      HudIcons.picture(canvas, this.texture.m_94041999(), x, y, size, this.picture == null ? color : -1);
   }

   private static int[] read(String data) {
      try {
         BufferedImage image = SizedImage.read(new ByteArrayInputStream(Base64.getDecoder().decode(data)), 64);
         return image == null ? null : image.getRGB(0, 0, 64, 64, null, 0, 64);
      } catch (RuntimeException | IOException var2) {
         AetherisClient.LOGGER.debug("Bad server icon: {}", var2.getMessage());
         return null;
      }
   }

   void free() {
      if (this.texture != null) {
         this.texture.m_39685013();
         this.texture = null;
      }
   }
}
