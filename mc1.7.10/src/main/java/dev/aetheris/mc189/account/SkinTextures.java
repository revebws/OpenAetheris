package dev.aetheris.mc189.account;

import com.mojang.authlib.GameProfile;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.gui.SizedImage;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_82920792;
import net.minecraft.unmapped.C_87604186;

public final class SkinTextures {
   private static final Map<String, SkinTextures.Skin> ACCOUNTS = new HashMap<>();
   private static final Map<String, SkinTextures.Skin> FILES = new HashMap<>();
   private static final Map<String, SkinTextures.Skin> URLS = new HashMap<>();
   private static final Map<String, Boolean> FETCHING = new HashMap<>();
   public static SkinTextures.Source source = (profile, fresh) -> Minecraft.m_20213497().m_00670264().fillProfileProperties(profile, fresh);
   private static final FaceLookup LOOKUP = new FaceLookup();
   private static final ExecutorService FACES = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Aetheris account faces");
      t.setDaemon(true);
      return t;
   });

   private SkinTextures() {
   }

   public static SkinTextures.Skin account(AccountManager.Entry e) {
      return player(e.uuid, e.name, e.microsoft);
   }

   public static SkinTextures.Skin session() {
      C_87604186 s = Minecraft.m_20213497().m_69521290();
      return player(s.m_27174212(), s.m_46001946(), SkinService.signedIn());
   }

   public static SkinTextures.Skin player(String playerId, String name, boolean online) {
      String uuidHex = key(playerId);
      SkinTextures.Skin s = ACCOUNTS.get(uuidHex);
      if (s == null) {
         UUID id = uuid(uuidHex);
         s = new SkinTextures.Skin();
         s.slim = "slim".equals(DefaultPlayerSkin.getSkinType(id));
         s.location = DefaultPlayerSkin.getDefaultSkin(id);
         ACCOUNTS.put(uuidHex, s);
      }

      int asked = online ? LOOKUP.ask(uuidHex, System.nanoTime()) : 0;
      if (asked != 0) {
         boolean fresh = LOOKUP.failures(uuidHex) > 0;
         FACES.execute(() -> look(uuidHex, new GameProfile(uuid(uuidHex), name), fresh, asked));
      }

      return s;
   }

   private static void look(String uuidHex, GameProfile who, boolean fresh, int asked) {
      Minecraft mc = Minecraft.m_20213497();

      GameProfile full;
      try {
         GameProfile own = !fresh && signedInAs(who) ? Game.ownProfile(mc, who) : null;
         if (own != null) {
            full = own;
            if (!signedInAs(who)) {
               full = who;
            }
         } else {
            full = source.fill(who, fresh);
         }
      } catch (RuntimeException var7) {
         full = who;
      }

      GameProfile found = full;
      mc.m_78135006(() -> {
         if (LOOKUP.answered(uuidHex, asked, !found.getProperties().isEmpty(), System.nanoTime())) {
            Game.loadSkin(mc, found, (location, slim) -> put(uuidHex, asked, location, slim));
         }
      });
   }

   private static boolean signedInAs(GameProfile who) {
      return who.getId().equals(Minecraft.m_20213497().m_69521290().m_57854410().getId());
   }

   private static void put(String uuidHex, int asked, C_22168528 location, boolean slim) {
      Minecraft.m_20213497().m_78135006(() -> {
         if (LOOKUP.current(uuidHex, asked)) {
            SkinTextures.Skin loaded = new SkinTextures.Skin();
            loaded.slim = slim;
            loaded.location = location;
            ACCOUNTS.put(uuidHex, loaded);
         }
      });
   }

   public static void now(String url, boolean slim) {
      Minecraft mc = Minecraft.m_20213497();
      String uuidHex = key(mc.m_69521290().m_27174212());
      int known = LOOKUP.known(uuidHex);
      if (url == null) {
         put(uuidHex, known, DefaultPlayerSkin.getDefaultSkin(uuid(uuidHex)), "slim".equals(DefaultPlayerSkin.getSkinType(uuid(uuidHex))));
      } else if (ours(url)) {
         Game.loadSkin(mc, url, location -> put(uuidHex, known, location, slim));
      }
   }

   private static String key(String uuid) {
      return uuid.replace("-", "").toLowerCase(Locale.ROOT);
   }

   private static boolean ours(String url) {
      return url.startsWith("http://textures.minecraft.net/") || url.startsWith("https://textures.minecraft.net/");
   }

   public static void inUse(Consumer<C_22168528> used) {
      for (SkinTextures.Skin s : ACCOUNTS.values()) {
         used.accept(s.location);
      }
   }

   public static SkinTextures.Skin file(File f) {
      String key = f.getPath() + "@" + f.lastModified();
      if (FILES.containsKey(key)) {
         return FILES.get(key);
      } else {
         SkinTextures.Skin s = null;

         try {
            BufferedImage img = read(f);
            if (img != null) {
               s = upload(img);
               if (s != null) {
                  s.slim = slim(img);
               }
            }
         } catch (RuntimeException | IOException var4) {
            s = null;
         }

         FILES.put(key, s);
         return s;
      }
   }

   public static SkinTextures.Skin url(String url, boolean slim) {
      SkinTextures.Skin s = URLS.get(url);
      if (s != null) {
         s.slim = slim;
         return s;
      } else if (!FETCHING.containsKey(url) && ours(url)) {
         FETCHING.put(url, true);
         Thread t = new Thread(() -> {
            try {
               HttpURLConnection c = (HttpURLConnection)new URL(url.replace("http://", "https://")).openConnection();
               c.setConnectTimeout(8000);
               c.setReadTimeout(15000);

               BufferedImage img;
               try (InputStream in = c.getInputStream()) {
                  img = SizedImage.read(in, 64, 32);
               }

               if (img != null) {
                  Minecraft.m_20213497().m_78135006(() -> {
                     SkinTextures.Skin loaded = upload(img);
                     if (loaded != null) {
                        loaded.slim = slim;
                        URLS.put(url, loaded);
                     }
                  });
               }
            } catch (RuntimeException | IOException var9) {
            }
         }, "Aetheris skin preview");
         t.setDaemon(true);
         t.start();
         return null;
      } else {
         return null;
      }
   }

   public static void releaseFiles() {
      for (SkinTextures.Skin s : FILES.values()) {
         if (s != null && s.own != null) {
            s.own.m_39685013();
         }
      }

      FILES.clear();
   }

   private static BufferedImage read(File f) throws IOException {
      BufferedImage var2;
      try (InputStream in = new FileInputStream(f)) {
         var2 = SizedImage.read(in, 64, 32);
      }

      return var2;
   }

   public static boolean looksSlim(File f) {
      try {
         BufferedImage img = read(f);
         return img != null && slim(img);
      } catch (RuntimeException | IOException var2) {
         return false;
      }
   }

   private static boolean slim(BufferedImage img) {
      return img.getWidth() == 64 && img.getHeight() == 64 && img.getRGB(55, 20) >>> 24 == 0 && img.getRGB(54, 20) >>> 24 == 0;
   }

   private static SkinTextures.Skin upload(BufferedImage img) {
      if (img.getWidth() == 64 && (img.getHeight() == 64 || img.getHeight() == 32)) {
         BufferedImage full = new BufferedImage(64, 64, 2);
         Graphics2D g = full.createGraphics();
         g.drawImage(img, 0, 0, null);
         g.dispose();
         if (img.getHeight() == 32) {
            mirror(full, 44, 20, 36, 52);
            mirror(full, 4, 20, 20, 52);
         }

         SkinTextures.Skin s = new SkinTextures.Skin();
         s.own = new C_66554568(full);
         s.texture = s.own.m_94041999();
         return s;
      } else {
         return null;
      }
   }

   private static void mirror(BufferedImage img, int sx, int sy, int dx, int dy) {
      for (int y = 0; y < 12; y++) {
         for (int x = 0; x < 4; x++) {
            img.setRGB(dx + 3 - x, dy + y, img.getRGB(sx + x, sy + y));
         }
      }
   }

   private static int textureId(C_22168528 location) {
      C_82920792 tm = Minecraft.m_20213497().m_65924382();
      C_65241354 t = tm.m_17123242(location);
      if (t == null) {
         tm.m_69671809(location);
         t = tm.m_17123242(location);
      }

      return t == null ? 0 : t.m_94041999();
   }

   static UUID uuid(String hex) {
      String h = hex.replace("-", "");
      return h.length() != 32
         ? UUID.nameUUIDFromBytes(hex.getBytes(StandardCharsets.UTF_8))
         : UUID.fromString(h.substring(0, 8) + "-" + h.substring(8, 12) + "-" + h.substring(12, 16) + "-" + h.substring(16, 20) + "-" + h.substring(20));
   }

   public static final class Skin {
      public boolean slim;
      int texture;
      C_22168528 location;
      C_66554568 own;

      public C_22168528 location() {
         return this.location;
      }

      public int texture() {
         return this.location != null ? SkinTextures.textureId(this.location) : this.texture;
      }
   }

   public interface Source {
      GameProfile fill(GameProfile var1, boolean var2);
   }
}
