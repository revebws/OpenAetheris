package dev.aetheris.mc189.fixes;

import dev.aetheris.mc189.perf.skin.PreparedSkin;
import dev.aetheris.mc189.skin3d.SolidSkins;
import java.io.File;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_68075090;
import net.minecraft.unmapped.C_82920792;

public final class OldSkins {
   public static final OldSkins GAME = new OldSkins();
   static final long KEEP = TimeUnit.MINUTES.toNanos(10L);
   private static final long EVERY = TimeUnit.SECONDS.toNanos(30L);
   static final int AT_ONCE = 16;
   private static final int REMEMBERED = 20000;
   public static long now = System.nanoTime();
   public static long ahead;
   private final Map<C_22168528, OldSkins.Skin> skins = new HashMap<>();
   private final ArrayDeque<C_22168528> leaving = new ArrayDeque<>();
   private final Map<C_22168528, OldSkins.Gone> gone = new LinkedHashMap<C_22168528, OldSkins.Gone>() {
      @Override
      protected boolean removeEldestEntry(Entry<C_22168528, OldSkins.Gone> eldest) {
         return this.size() > 20000;
      }
   };
   private File folder;
   private long next = now + EVERY;

   public synchronized void handedOut(C_22168528 location, C_65241354 registered, String url, boolean cape, File folder) {
      this.folder = folder;
      OldSkins.Skin s = this.skins.get(location);
      if (s != null && s.picture == registered) {
         s.used = now;
      } else if (registered instanceof C_63022874 picture) {
         this.skins.put(location, new OldSkins.Skin(picture, url, cape));
         this.gone.remove(location);
      } else {
         this.skins.remove(location);
      }
   }

   public synchronized int tick(C_82920792 textures, Consumer<Consumer<C_22168528>> users) {
      now = System.nanoTime() + ahead;
      if (now - this.next >= 0L) {
         this.next = now + EVERY;
         users.accept(locationx -> {
            OldSkins.Skin sx = locationx == null ? null : this.skins.get(locationx);
            if (sx != null) {
               sx.used = now;
            }
         });
         this.leaving.clear();
         this.skins.forEach((locationx, sx) -> {
            if (sx.old()) {
               this.leaving.add(locationx);
            }
         });
      }

      int freed = 0;

      while (freed < 16 && !this.leaving.isEmpty()) {
         C_22168528 location = this.leaving.poll();
         OldSkins.Skin s = this.skins.get(location);
         if (s != null && s.old()) {
            this.free(textures, location, s);
            freed++;
         }
      }

      return freed;
   }

   private void free(C_82920792 textures, C_22168528 location, OldSkins.Skin s) {
      this.skins.remove(location);
      SolidSkins.GAME.forget(s.picture);
      if (textures.m_17123242(location) == s.picture) {
         ((OldSkins.Textures)textures).aetheris$forget(location);
         this.gone.put(location, new OldSkins.Gone(s.url, s.cape));
      }

      s.picture.m_39685013();
      PreparedSkin.forget(this.file(location));
   }

   public synchronized C_45915694 back(C_22168528 location) {
      OldSkins.Gone g = this.gone.remove(location);
      if (g == null) {
         return null;
      } else {
         C_63022874 picture = new C_63022874(this.file(location), g.url, DefaultPlayerSkin.getDefaultSkinLegacy(), g.cape ? null : new C_68075090());
         this.skins.put(location, new OldSkins.Skin(picture, g.url, g.cape));
         return picture;
      }
   }

   private File file(C_22168528 location) {
      String hash = location.m_88974028().substring("skins/".length());
      return new File(new File(this.folder, hash.length() > 2 ? hash.substring(0, 2) : "xx"), hash);
   }

   public synchronized int count() {
      return this.skins.size();
   }

   private record Gone(String url, boolean cape) {
   }

   public interface Loader {
      File aetheris$folder();
   }

   public interface Picture {
      long aetheris$drawn();

      boolean aetheris$loading();
   }

   private static final class Skin {
      final C_63022874 picture;
      final String url;
      final boolean cape;
      long used = OldSkins.now;

      Skin(C_63022874 picture, String url, boolean cape) {
         this.picture = picture;
         this.url = url;
         this.cape = cape;
      }

      boolean old() {
         OldSkins.Picture p = (OldSkins.Picture)this.picture;
         return OldSkins.now - this.used > OldSkins.KEEP && OldSkins.now - p.aetheris$drawn() > OldSkins.KEEP && !p.aetheris$loading();
      }
   }

   public interface Textures {
      void aetheris$forget(C_22168528 var1);
   }
}
