package dev.aetheris.mc189.skin3d;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.skins3d.SkinPixelsAccessor;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import net.minecraft.unmapped.C_63022874;

public final class SolidSkins {
   public static final SolidSkins GAME = new SolidSkins();
   public static final int UNKNOWN = -1;
   public static final int FLAT = -2;
   private static final ExecutorService MAKER = Executors.newSingleThreadExecutor(r -> {
      Thread t = new Thread(r, "Aetheris 3D skins");
      t.setDaemon(true);
      t.setPriority(1);
      return t;
   });
   private final Map<SolidSkins.Look, SolidSkins.Entry> skins = new HashMap<>();
   private long tick;

   private SolidSkins() {
   }

   public void tick() {
      this.tick++;

      for (SolidSkins.Entry e : this.skins.values()) {
         if (e.work != null && e.work.isDone()) {
            finish(e);
         }
      }
   }

   private static void finish(SolidSkins.Entry e) {
      e.quads = -2;

      try {
         float[][] faces = e.work.get();
         if (faces != null) {
            int sum = 0;

            for (float[] f : faces) {
               sum += f.length / 20;
            }

            if (sum > 0) {
               e.faces = faces;
               e.quads = sum;
            }
         }
      } catch (ExecutionException | InterruptedException var7) {
         AetherisClient.LOGGER.warn("[3D skins] a skin stays flat", var7);
      }

      e.work = null;
   }

   public int faces(C_63022874 picture, boolean slim) {
      SolidSkins.Entry e = this.skins.get(new SolidSkins.Look(picture, slim));
      return e == null ? -1 : e.quads;
   }

   public void make(C_63022874 picture, boolean slim) {
      this.skins.computeIfAbsent(new SolidSkins.Look(picture, slim), look -> {
         BufferedImage image = ((SkinPixelsAccessor)picture).aetheris$pixels();
         SolidSkins.Entry e = new SolidSkins.Entry();
         e.used = this.tick;
         e.work = MAKER.submit(() -> {
            int w = image.getWidth();
            int h = image.getHeight();
            long[] visible = w <= 256 && h <= 256 ? SolidSkin.visible(image.getRGB(0, 0, w, h, null, 0, w), w, h) : null;
            return visible == null ? null : SolidSkin.faces(visible, slim);
         });
         return e;
      });
   }

   public void use(C_63022874 picture, boolean slim) {
      SolidSkins.Entry e = this.skins.get(new SolidSkins.Look(picture, slim));
      if (e != null) {
         e.used = this.tick;
      }
   }

   public SolidSkin get(C_63022874 picture, boolean slim, int budget) {
      SolidSkins.Entry e = this.skins.get(new SolidSkins.Look(picture, slim));
      if (e != null && e.quads >= 0) {
         if (e.skin == null) {
            while (this.quads() + e.quads > budget) {
               if (!this.dropOldest()) {
                  return null;
               }
            }

            e.skin = new SolidSkin(e.faces);
            e.faces = null;
         }

         return e.skin;
      } else {
         return null;
      }
   }

   private boolean dropOldest() {
      SolidSkins.Look oldest = null;
      long used = this.tick;

      for (Map.Entry<SolidSkins.Look, SolidSkins.Entry> e : this.skins.entrySet()) {
         if (e.getValue().skin != null && e.getValue().used < used) {
            oldest = e.getKey();
            used = e.getValue().used;
         }
      }

      if (oldest == null) {
         return false;
      } else {
         this.skins.remove(oldest).skin.free();
         return true;
      }
   }

   public int quads() {
      int sum = 0;

      for (SolidSkins.Entry e : this.skins.values()) {
         sum += e.skin == null ? 0 : e.quads;
      }

      return sum;
   }

   public void forget(C_63022874 picture) {
      if (!this.skins.isEmpty()) {
         Iterator<Map.Entry<SolidSkins.Look, SolidSkins.Entry>> i = this.skins.entrySet().iterator();

         while (i.hasNext()) {
            Map.Entry<SolidSkins.Look, SolidSkins.Entry> e = i.next();
            if (e.getKey().picture == picture) {
               free(e.getValue());
               i.remove();
            }
         }
      }
   }

   public void clear() {
      if (!this.skins.isEmpty()) {
         this.skins.values().forEach(SolidSkins::free);
         this.skins.clear();
      }
   }

   private static void free(SolidSkins.Entry e) {
      if (e.work != null) {
         e.work.cancel(false);
      }

      if (e.skin != null) {
         e.skin.free();
      }
   }

   public int[] sizes() {
      return this.skins.values().stream().filter(e -> e.skin != null).mapToInt(e -> e.quads).toArray();
   }

   private static final class Entry {
      Future<float[][]> work;
      float[][] faces;
      int quads = -1;
      SolidSkin skin;
      long used;
   }

   private record Look(C_63022874 picture, boolean slim) {
   }
}
