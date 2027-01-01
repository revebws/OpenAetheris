package dev.aetheris.mc189.features;

import dev.aetheris.core.Category;
import dev.aetheris.core.Module;
import dev.aetheris.core.setting.EnumSetting;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.fixes.OldSkins;
import dev.aetheris.mc189.gui.SizedImage;
import dev.aetheris.module.CapeDesign;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_82920792;

public final class LocalCape extends Module {
   private static final long AGAIN = 30000000000L;
   private static final C_22168528 PICTURE = new C_22168528("aetheris", "worn_cape");
   private static final int LARGEST = 65536;
   public final EnumSetting<CapeDesign> design = this.add(new EnumSetting<>("design", "Design", CapeDesign.MIGRATOR))
      .describe("Click for the list, or right-click for the one before.");
   private CapeDesign asked;
   private long again;
   private CapeDesign shown;

   public LocalCape() {
      super("cape", "Cape", "Wear one of Minecraft's capes. Only you see it, from behind and in your inventory.", Category.VISUAL, false);
   }

   public C_22168528 on(C_42232651 player) {
      return this.isEnabled() && player == Minecraft.m_20213497().f_28396371 ? this.picture() : null;
   }

   public C_22168528 picture() {
      CapeDesign want = this.design.get();
      if (want != this.asked || this.again != 0L && System.nanoTime() - this.again >= 0L) {
         this.asked = want;
         this.again = 0L;
         Path folder = ((OldSkins.Loader)Minecraft.m_20213497().m_00917909()).aetheris$folder().toPath();
         Thread t = new Thread(() -> this.load(want, folder), "Aetheris cape");
         t.setDaemon(true);
         t.start();
      }

      return want == this.shown ? PICTURE : null;
   }

   private void load(CapeDesign want, Path folder) {
      BufferedImage image = null;

      try {
         image = want.key() == null ? bundled(want) : downloaded(want.key(), folder);
      } catch (RuntimeException | IOException var5) {
         AetherisClient.LOGGER.info("[cape] {} cannot be loaded: {}", want, var5.toString());
      }

      BufferedImage loaded = image;
      Minecraft.m_20213497().m_78135006(() -> {
         if (want == this.asked) {
            if (loaded == null) {
               this.again = System.nanoTime() + 30000000000L | 1L;
            } else {
               C_82920792 textures = Minecraft.m_20213497().m_65924382();
               if (this.shown != null) {
                  textures.m_85604610(PICTURE);
               }

               textures.m_33729172(PICTURE, new C_66554568(loaded));
               this.shown = want;
            }
         }
      });
   }

   private static BufferedImage bundled(CapeDesign want) throws IOException {
      BufferedImage var2;
      try (InputStream in = LocalCape.class.getResourceAsStream("/assets/aetheris/capes/" + want.file())) {
         if (in == null) {
            throw new FileNotFoundException(want.file());
         }

         var2 = SizedImage.read(in, 32);
      }

      return var2;
   }

   static BufferedImage downloaded(String key, Path folder) throws IOException {
      Path file = folder.resolve(key.substring(0, 2)).resolve(key);
      if (Files.isRegularFile(file) && Files.size(file) <= 65536L) {
         BufferedImage kept = image(Files.readAllBytes(file));
         if (kept != null) {
            return kept;
         }
      }

      HttpURLConnection c = (HttpURLConnection)new URL("https://textures.minecraft.net/texture/" + key).openConnection(Minecraft.m_20213497().m_18834917());
      c.setConnectTimeout(8000);
      c.setReadTimeout(15000);

      byte[] data;
      try (InputStream in = c.getInputStream()) {
         data = in.readNBytes(65537);
      }

      BufferedImage image = data.length > 65536 ? null : image(data);
      if (image == null) {
         throw new IOException("the answer is not a cape");
      } else {
         try {
            Files.createDirectories(file.getParent());
            Path part = Files.createTempFile(file.getParent(), "cape", ".part");

            try {
               Files.write(part, data);
               Files.move(part, file, StandardCopyOption.REPLACE_EXISTING);
            } finally {
               Files.deleteIfExists(part);
            }
         } catch (IOException var15) {
            AetherisClient.LOGGER.info("[cape] not kept: {}", var15.toString());
         }

         return image;
      }
   }

   private static BufferedImage image(byte[] data) throws IOException {
      return SizedImage.read(new ByteArrayInputStream(data), 32);
   }
}
