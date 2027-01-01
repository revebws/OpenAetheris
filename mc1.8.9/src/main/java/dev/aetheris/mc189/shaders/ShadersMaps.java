package dev.aetheris.mc189.shaders;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.TextureMirror;
import dev.aetheris.mc189.mixin.ShadersMapsSpriteAccessor;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_08507682;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_34530577;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_52500310;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_88095733;

public final class ShadersMaps {
   static final int NORMAL_DEFAULT = -8421377;
   static final int SPECULAR_DEFAULT = 0;
   private static boolean normalsOn;
   private static boolean specularOn;
   private static boolean active;
   private static int atlasN;
   private static int atlasS;
   private static int atlasGl;
   private static boolean atlasDirty = true;
   private static final List<ShadersMaps.Animated> animated = new ArrayList<>();
   private static final Map<C_22168528, int[]> textureMaps = new HashMap<>();
   private static int[] sent = new int[0];
   private static Object sentTo;

   private ShadersMaps() {
   }

   static void configure(boolean on, boolean normals, boolean specular) {
      boolean want = on && (normals || specular);
      if (want != active || normals != normalsOn || specular != specularOn) {
         free();
         active = want;
         normalsOn = normals;
         specularOn = specular;
         atlasDirty = true;
         if (active) {
            scanTextures(Minecraft.m_20213497());
         }
      }
   }

   public static void atlasStitched(C_83717615 map) {
      if (map == Minecraft.m_20213497().m_62864302() || atlasGl == 0 || map.m_94041999() == atlasGl) {
         atlasDirty = true;
      }
   }

   public static void textureLoaded(C_22168528 loc, C_65241354 tex) {
      if (active && tex instanceof C_45915694 && !(tex instanceof C_83717615)) {
         Minecraft mc = Minecraft.m_20213497();
         if (mc.m_33616981()) {
            int[] old = textureMaps.remove(loc);
            if (old != null) {
               deleteAll(old);
            }

            load(mc.m_11332062(), loc);
         }
      }
   }

   static int[] table(Object pack) {
      if (!active) {
         if (sent.length == 0 && sentTo == pack) {
            return null;
         } else {
            sent = new int[0];
            sentTo = pack;
            return sent;
         }
      } else {
         Minecraft mc = Minecraft.m_20213497();
         C_83717615 atlas = mc.m_62864302();
         if (atlasDirty && atlas != null) {
            atlasDirty = false;
            buildAtlasSafely(mc, atlas);
         }

         int[] t = new int[3 * (1 + textureMaps.size())];
         int n = 0;
         if (atlas != null && (atlasN != 0 || atlasS != 0)) {
            n = put(t, n, atlas.m_94041999(), atlasN, atlasS);
         }

         Map<C_22168528, C_65241354> loaded = ((ShadersMaps.Textures)mc.m_65924382()).aetheris$mapsTextures();

         for (Entry<C_22168528, int[]> e : textureMaps.entrySet()) {
            C_65241354 o = loaded.get(e.getKey());
            if (o != null) {
               n = put(t, n, o.m_94041999(), e.getValue()[0], e.getValue()[1]);
            }
         }

         int[] table = Arrays.copyOf(t, n);
         if (sentTo == pack && Arrays.equals(table, sent)) {
            return null;
         } else {
            sent = table;
            sentTo = pack;
            return table;
         }
      }
   }

   static void resend() {
      sentTo = null;
   }

   static int[] atlasHandles() {
      return new int[]{
         atlasGl == 0 ? 0 : TextureMirror.handleOf(atlasGl), atlasN == 0 ? 0 : TextureMirror.handleOf(atlasN), atlasS == 0 ? 0 : TextureMirror.handleOf(atlasS)
      };
   }

   static int atlasMap(boolean specular) {
      if (atlasDirty && active) {
         Minecraft mc = Minecraft.m_20213497();
         if (mc.m_62864302() != null) {
            atlasDirty = false;
            buildAtlasSafely(mc, mc.m_62864302());
         }
      }

      return specular ? atlasS : atlasN;
   }

   private static int put(int[] t, int n, int baseGl, int nGl, int sGl) {
      int base = baseGl > 0 ? TextureMirror.handleOf(baseGl) : 0;
      int hn = nGl > 0 ? TextureMirror.handleOf(nGl) : 0;
      int hs = sGl > 0 ? TextureMirror.handleOf(sGl) : 0;
      if (base > 0 && (hn > 0 || hs > 0)) {
         t[n] = base;
         t[n + 1] = Math.max(hn, 0);
         t[n + 2] = Math.max(hs, 0);
         return n + 3;
      } else {
         return n;
      }
   }

   private static void buildAtlasSafely(Minecraft mc, C_83717615 atlas) {
      try {
         buildAtlas(mc, atlas);
      } catch (RuntimeException var3) {
         AetherisClient.LOGGER.warn("[shaders] normal / specular atlas not made", var3);
         deleteAtlas();
         atlasGl = atlas.m_94041999();
      }
   }

   private static void buildAtlas(Minecraft mc, C_83717615 atlas) {
      deleteAtlas();
      int w = ShadersAtlas.width(atlas);
      int h = ShadersAtlas.height(atlas);
      if (w > 0 && h > 0) {
         long t0 = System.nanoTime();
         ShadersMaps.Atlas a = (ShadersMaps.Atlas)atlas;
         int levels = Math.max(0, a.aetheris$mipmapLevels());
         C_52500310 rm = mc.m_11332062();
         Map<C_74688326, BufferedImage[]> found = new HashMap<>();

         for (C_74688326 s : a.aetheris$sprites().values()) {
            C_22168528 base = spriteLocation(s.m_27627210());
            BufferedImage n = normalsOn ? image(rm, suffixed(base, "_n")) : null;
            BufferedImage sp = specularOn ? image(rm, suffixed(base, "_s")) : null;
            if (n != null || sp != null) {
               found.put(s, new BufferedImage[]{n, sp});
            }
         }

         if (found.isEmpty()) {
            atlasGl = atlas.m_94041999();
         } else {
            int bound = TextureMirror.boundNow();

            try {
               if (normalsOn) {
                  atlasN = makeAtlas(w, h, levels, -8421377, found, 0);
               }

               if (specularOn) {
                  atlasS = makeAtlas(w, h, levels, 0, found, 1);
               }
            } finally {
               TextureMirror.bindTexture(bound);
            }

            atlasGl = atlas.m_94041999();
            AetherisClient.LOGGER
               .info(
                  "[shaders] normal / specular atlas {}x{} ({} mipmap levels): {} sprites with maps, {} animated, {} ms",
                  w,
                  h,
                  levels,
                  found.size(),
                  animated.size(),
                  (System.nanoTime() - t0) / 1000000L
               );
         }
      }
   }

   private static int makeAtlas(int w, int h, int levels, int fill, Map<C_74688326, BufferedImage[]> found, int which) {
      int gl = C_88095733.m_92095050();
      C_88095733.m_61203225(gl, levels, w, h);
      int[][] all = new int[levels + 1][];

      for (int l = 0; l <= levels; l++) {
         all[l] = new int[Math.max(1, w >> l) * Math.max(1, h >> l)];
         Arrays.fill(all[l], fill);
      }

      C_88095733.m_59643096(all, w, h, 0, 0, false, false);

      for (Entry<C_74688326, BufferedImage[]> e : found.entrySet()) {
         BufferedImage img = e.getValue()[which];
         if (img != null) {
            C_74688326 s = e.getKey();
            int sw = s.m_84112139();
            int sh = s.m_32165798();
            int[][][] frames = frames(img, sw, sh, levels);
            int shown = frameShown(s, frames.length);
            TextureMirror.bindTexture(gl);
            C_88095733.m_59643096(frames[shown], sw, sh, s.m_13377709(), s.m_57418196(), false, false);
            if (frames.length > 1 && s.m_11365928()) {
               ShadersMaps.Animated an = new ShadersMaps.Animated(s, gl, frames);
               an.shown = shown;
               animated.add(an);
            }
         }
      }

      return gl;
   }

   public static void animate(C_83717615 map) {
      if (!animated.isEmpty() && map.m_94041999() == atlasGl) {
         int bound = -1;

         for (ShadersMaps.Animated a : animated) {
            int f = frameShown(a.sprite, a.frames.length);
            if (f != a.shown) {
               if (bound < 0) {
                  bound = TextureMirror.boundNow();
               }

               a.shown = f;
               TextureMirror.bindTexture(a.gl);
               C_88095733.m_59643096(a.frames[f], a.sprite.m_84112139(), a.sprite.m_32165798(), a.sprite.m_13377709(), a.sprite.m_57418196(), false, false);
            }
         }

         if (bound >= 0) {
            TextureMirror.bindTexture(bound);
         }
      }
   }

   private static int frameShown(C_74688326 s, int frames) {
      if (frames > 1 && s.m_11365928()) {
         ShadersMapsSpriteAccessor acc = (ShadersMapsSpriteAccessor)s;
         C_08507682 m = acc.aetheris$mapsAnimation();
         int counter = acc.aetheris$mapsFrameCounter();
         int index = m == null ? counter : m.m_22010378(counter);
         return Math.floorMod(index, frames);
      } else {
         return 0;
      }
   }

   private static int[][][] frames(BufferedImage img, int sw, int sh, int levels) {
      int iw = img.getWidth();
      int ih = img.getHeight();
      int fh = Math.max(1, Math.round(sh * ((float)iw / sw)));
      int count = Math.max(1, ih / fh);
      int[][][] out = new int[count][][];
      int[] src = img.getRGB(0, 0, iw, ih, null, 0, iw);

      for (int f = 0; f < count; f++) {
         int[] px = new int[sw * sh];

         for (int y = 0; y < sh; y++) {
            int sy = Math.min(ih - 1, f * fh + (int)((y + 0.5F) * fh / sh));

            for (int x = 0; x < sw; x++) {
               int sx = Math.min(iw - 1, (int)((x + 0.5F) * iw / sw));
               px[y * sw + x] = src[sy * iw + sx];
            }
         }

         int[][] mips = new int[levels + 1][];
         mips[0] = px;
         out[f] = levels > 0 ? C_88095733.m_28907107(levels, sw, mips) : mips;
      }

      return out;
   }

   private static void scanTextures(Minecraft mc) {
      Map<C_22168528, C_65241354> loaded = ((ShadersMaps.Textures)mc.m_65924382()).aetheris$mapsTextures();
      C_52500310 rm = mc.m_11332062();

      for (Entry<C_22168528, C_65241354> e : new ArrayList<>(loaded.entrySet())) {
         if (e.getValue() instanceof C_45915694 && !(e.getValue() instanceof C_83717615)) {
            load(rm, e.getKey());
         }
      }
   }

   private static void load(C_52500310 rm, C_22168528 loc) {
      if (loc.m_88974028().endsWith(".png")) {
         BufferedImage n = normalsOn ? image(rm, suffixed(loc, "_n")) : null;
         BufferedImage s = specularOn ? image(rm, suffixed(loc, "_s")) : null;
         if (n != null || s != null) {
            int bound = TextureMirror.boundNow();
            int[] gl = new int[]{upload(n), upload(s)};
            TextureMirror.bindTexture(bound);
            textureMaps.put(loc, gl);
         }
      }
   }

   private static int upload(BufferedImage img) {
      if (img == null) {
         return 0;
      } else {
         int gl = C_88095733.m_92095050();
         C_88095733.m_49028535(gl, img, false, false);
         return gl;
      }
   }

   private static C_22168528 spriteLocation(String name) {
      C_22168528 r = new C_22168528(name);
      return new C_22168528(r.m_28565097(), "textures/" + r.m_88974028() + ".png");
   }

   static C_22168528 suffixed(C_22168528 loc, String suffix) {
      String p = loc.m_88974028();
      int dot = p.lastIndexOf(46);
      String q = dot > p.lastIndexOf(47) ? p.substring(0, dot) + suffix + p.substring(dot) : p + suffix;
      return new C_22168528(loc.m_28565097(), q);
   }

   private static BufferedImage image(C_52500310 rm, C_22168528 loc) {
      C_34530577 r;
      try {
         r = rm.m_47960211(loc);
      } catch (IOException var7) {
         return null;
      }

      try {
         BufferedImage var4;
         try (InputStream in = r.m_96038928()) {
            var4 = ImageIO.read(in);
         }

         return var4;
      } catch (RuntimeException | IOException var9) {
         AetherisClient.LOGGER.warn("[shaders] {}: {}", loc, var9.toString());
         return null;
      }
   }

   private static void deleteAtlas() {
      deleteAll(new int[]{atlasN, atlasS});
      atlasS = 0;
      atlasN = 0;
      animated.clear();
   }

   private static void deleteAll(int[] gl) {
      for (int g : gl) {
         if (g > 0) {
            C_88095733.m_63913887(g);
         }
      }
   }

   private static void free() {
      deleteAtlas();
      atlasGl = 0;

      for (int[] g : textureMaps.values()) {
         deleteAll(g);
      }

      textureMaps.clear();
   }

   private static final class Animated {
      final C_74688326 sprite;
      final int gl;
      final int[][][] frames;
      int shown = -1;

      Animated(C_74688326 sprite, int gl, int[][][] frames) {
         this.sprite = sprite;
         this.gl = gl;
         this.frames = frames;
      }
   }

   public interface Atlas {
      Map<String, C_74688326> aetheris$sprites();

      int aetheris$mipmapLevels();
   }

   public interface Textures {
      Map<C_22168528, C_65241354> aetheris$mapsTextures();
   }
}
