package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.game.Game;
import dev.aetheris.mc189.perf.mixin.d3d11frame.EntityRendererD3d11FrameAccessor;
import dev.aetheris.mc189.perf.mixin.texmirror.AbstractTextureTexMirrorAccessor;
import dev.aetheris.mc189.perf.mixin.texmirror.TextureAtlasSpriteTexMirrorAccessor;
import dev.aetheris.mc189.perf.mixin.texmirror.TextureManagerTexMirrorAccessor;
import dev.aetheris.mc189.perf.mixin.texmirror.TextureMapTexMirrorAccessor;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.unmapped.C_08507682;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_43134216;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_52359403;
import net.minecraft.unmapped.C_63022874;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_68075090;
import net.minecraft.unmapped.C_74688326;
import net.minecraft.unmapped.C_75568734;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_85717331;
import net.minecraft.unmapped.C_88095733;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

final class TextureMirrorCheck {
   private static IntBuffer glBuffer;
   private static int[] glPixels = new int[0];
   private static int[] arcPixels = new int[0];
   private static final int SPRITE_SCALE = 8;
   static boolean captureNext;
   static TextureMirrorCheck.ViewShot captured;

   private TextureMirrorCheck() {
   }

   private static int[] glLevel(int level, int w, int h) {
      int gw = GL11.glGetTexLevelParameteri(3553, level, 4096);
      int gh = GL11.glGetTexLevelParameteri(3553, level, 4097);
      if (gw == w && gh == h) {
         int n = w * h;
         if (glBuffer == null || glBuffer.capacity() < n) {
            glBuffer = BufferUtils.createIntBuffer(n);
         }

         if (glPixels.length < n) {
            glPixels = new int[n];
         }

         glBuffer.clear();
         GL11.glGetTexImage(3553, level, 32993, 33639, glBuffer);
         glBuffer.get(glPixels, 0, n);
         return glPixels;
      } else {
         return null;
      }
   }

   private static int[] arcRegion(ArcRenderer arc, int handle, int level, int x, int y, int w, int h) {
      int n = w * h;
      if (arcPixels.length < n) {
         arcPixels = new int[n];
      }

      return arc.textureRead(handle, level, x, y, w, h, arcPixels, true) ? arcPixels : null;
   }

   static TextureMirrorCheck.Diff compareGl(ArcRenderer arc, TextureMirror.Entry e) {
      TextureMirrorCheck.Diff d = new TextureMirrorCheck.Diff();
      int prev = TextureMirror.glBoundNow();
      GlStateManager.bindTexture(e.name);

      try {
         for (int l = 0; l < e.levels; l++) {
            int w = Math.max(1, e.width >> l);
            int h = Math.max(1, e.height >> l);
            d.levels++;
            int[] gl = glLevel(l, w, h);
            if (gl == null) {
               d.differing += (long)w * h;
               if (d.first == null) {
                  d.first = "level " + l + ": GL level size differs from " + w + "x" + h;
               }
            } else {
               int[] a = arcRegion(arc, e.handle, l, 0, 0, w, h);
               if (a == null) {
                  d.differing += (long)w * h;
                  if (d.first == null) {
                     d.first = "level " + l + ": ARC read failed";
                  }
               } else {
                  d.texels += (long)w * h;
                  int i = 0;

                  for (int n = w * h; i < n; i++) {
                     if (gl[i] != a[i]) {
                        d.differing++;
                        if (d.first == null) {
                           d.first = String.format(Locale.ROOT, "level %d (%d,%d): GL #%08X, D3D11 #%08X", l, i % w, i / w, gl[i], a[i]);
                        }
                     }
                  }
               }
            }
         }

         if (e.levels < 16 && GL11.glGetTexLevelParameteri(3553, e.levels, 4096) != 0) {
            d.params = "GL has a level " + e.levels + " the mirror lacks";
         }

         String p = params(e);
         if (p != null && d.params == null) {
            d.params = p;
         }
      } finally {
         GlStateManager.bindTexture(prev);
      }

      return d;
   }

   private static String params(TextureMirror.Entry e) {
      int t = 3553;
      int[] pn = new int[]{10241, 10240, 10242, 10243, 33084, 33085};
      int[] mi = new int[]{e.minFilter, e.magFilter, e.wrapS, e.wrapT, e.baseLevel, e.maxLevel};
      String[] ni = new String[]{"min filter", "mag filter", "wrap s", "wrap t", "base level", "max level"};

      for (int i = 0; i < pn.length; i++) {
         int g = GL11.glGetTexParameteri(t, pn[i]);
         if (g != mi[i]) {
            return ni[i] + ": GL " + g + ", mirror " + mi[i];
         }
      }

      int[] pf = new int[]{33082, 33083, 34049};
      float[] mf = new float[]{e.minLod, e.maxLod, e.lodBias};
      String[] nf = new String[]{"min lod", "max lod", "lod bias"};

      for (int ix = 0; ix < pf.length; ix++) {
         float g = GL11.glGetTexParameterf(t, pf[ix]);
         if (Float.compare(g, mf[ix]) != 0) {
            return nf[ix] + ": GL " + g + ", mirror " + mf[ix];
         }
      }

      return null;
   }

   private static String kind(C_22168528 loc, C_65241354 t) {
      String path = loc == null ? "" : loc.m_88974028();
      if (t instanceof C_83717615) {
         return "atlas (TextureMap)";
      } else if (t instanceof C_63022874) {
         return "skin (ThreadDownloadImageData)";
      } else if (t instanceof C_66554568) {
         if (path.startsWith("dynamic/lightMap")) {
            return "lightmap (DynamicTexture)";
         } else {
            return path.startsWith("dynamic/map/") ? "map item (DynamicTexture)" : "other DynamicTexture";
         }
      } else if (t instanceof C_75568734) {
         return "LayeredTexture";
      } else if (t instanceof C_45915694 && path.startsWith("textures/font/")) {
         return "font page (SimpleTexture)";
      } else {
         return t instanceof C_45915694 && path.startsWith("textures/entity/")
            ? "entity (SimpleTexture)"
            : t.getClass().getSimpleName() + (t instanceof C_45915694 ? " (other)" : "");
      }
   }

   static int glName(C_65241354 t) {
      return t instanceof C_52359403 ? ((AbstractTextureTexMirrorAccessor)t).aetheris$texMirrorGlName() : t.m_94041999();
   }

   static void compareAll(Minecraft mc, ArcRenderer arc, String label, ArcFrame.Out out) {
      Map<C_22168528, C_65241354> map = ((TextureManagerTexMirrorAccessor)mc.m_65924382()).aetheris$texMirrorTextures();
      Map<String, long[]> kinds = new TreeMap<>();
      Map<String, List<String>> bad = new TreeMap<>();
      List<String> notMirrored = new ArrayList<>();
      List<String> glOnly = new ArrayList<>();
      List<String> deleted = new ArrayList<>();
      Set<Integer> seen = new HashSet<>();
      List<Object[]> todo = new ArrayList<>();
      todo.add(new Object[]{new C_22168528("aetheris", "missing_texture"), C_88095733.f_92114959});

      for (Entry<C_22168528, C_65241354> me : map.entrySet()) {
         todo.add(new Object[]{me.getKey(), me.getValue()});
      }

      for (Object[] o : todo) {
         C_22168528 loc = (C_22168528)o[0];
         C_65241354 t = (C_65241354)o[1];
         int name = glName(t);
         if (name > 0 && seen.add(name)) {
            String kind = t == C_88095733.f_92114959 ? "missing texture (DynamicTexture)" : kind(loc, t);
            TextureMirror.Entry e = TextureMirror.get(name);
            if (e != null || !TextureMirror.deletedByVanilla(name) && GL11.glIsTexture(name)) {
               if (e == null) {
                  notMirrored.add(loc + " (" + t.getClass().getSimpleName() + ", GL " + name + ")");
               } else if (e.glOnlyContent) {
                  glOnly.add(loc + " (GL " + name + ")");
               } else {
                  TextureMirrorCheck.Diff d = compareGl(arc, e);
                  long[] k = kinds.computeIfAbsent(kind, x -> new long[5]);
                  k[0]++;
                  k[2] += d.levels;
                  k[3] += d.texels;
                  k[4] += d.differing;
                  if (d.differing == 0L && !e.broken && d.params == null) {
                     k[1]++;
                  } else {
                     bad.computeIfAbsent(kind, x -> new ArrayList<>())
                        .add(
                           loc
                              + " GL "
                              + name
                              + " "
                              + e.width
                              + "x"
                              + e.height
                              + "x"
                              + e.levels
                              + (e.broken ? " (ARC upload failed earlier)" : "")
                              + ": "
                              + d.differing
                              + " texels differ, "
                              + d.first
                              + (d.params == null ? "" : ", parameters: " + d.params)
                        );
                  }
               }
            } else {
               deleted.add(loc + " (GL " + name + ")");
            }
         }
      }

      for (Entry<String, long[]> k : kinds.entrySet()) {
         long[] v = k.getValue();
         List<String> b = bad.get(k.getKey());
         out.check(
            label + ": " + k.getKey() + " identical in GL and D3D11 (texels, levels, sampler parameters)",
            b == null && v[3] > 0L,
            String.format(
               Locale.ROOT,
               "%d/%d textures identical, %d levels, %d texels compared%s",
               v[1],
               v[0],
               v[2],
               v[3],
               b == null ? "" : "; " + String.join("; ", b.subList(0, Math.min(4, b.size())))
            )
         );
      }

      int named = 0;
      String nameBad = null;

      for (TextureMirror.Entry m : TextureMirror.entries()) {
         int h = arc.textureByName(m.name);
         if (h == m.handle) {
            named++;
         } else if (nameBad == null) {
            nameBad = "GL " + m.name + " -> " + h + ", mirror handle " + m.handle;
         }
      }

      out.check(
         label + ": ARC resolves every mirrored GL name to its texture (arc_texture_by_name, for the compat pass)",
         nameBad == null && named > 0,
         named + " names" + (nameBad == null ? "" : "; first wrong: " + nameBad)
      );
      out.check(
         label + ": every TextureManager texture and the missing texture is mirrored",
         notMirrored.isEmpty(),
         notMirrored.isEmpty() ? seen.size() + " textures" : "not mirrored: " + String.join(", ", notMirrored)
      );
      if (!glOnly.isEmpty()) {
         out.note(label + ": GL-only content (glCopyTexSubImage2D), not compared: " + String.join(", ", glOnly));
      }

      if (!deleted.isEmpty()) {
         out.note(label + ": deleted in GL by vanilla, stale TextureManager entries (nothing to mirror): " + String.join(", ", deleted));
      }
   }

   private static int[][] expectedFrame(C_74688326 s) {
      TextureAtlasSpriteTexMirrorAccessor a = (TextureAtlasSpriteTexMirrorAccessor)s;
      int counter = a.aetheris$texMirrorFrameCounter();
      if (!(s instanceof C_43134216) && !(s instanceof C_85717331)) {
         C_08507682 m = a.aetheris$texMirrorAnimation();
         if (m == null) {
            return null;
         } else {
            int index = m.m_22010378(counter);
            int[][] blended = Game.blended(s, m, counter);
            if (blended != null) {
               return blended;
            } else {
               return index >= 0 && index < s.m_81249561() ? s.m_47634537(index) : null;
            }
         }
      } else {
         return counter < s.m_81249561() ? s.m_47634537(counter) : null;
      }
   }

   static void checkAnimations(Minecraft mc, ArcRenderer arc, boolean gl, TextureMirrorCheck.Anim t) {
      C_83717615 atlas = mc.m_62864302();
      TextureMirror.Entry e = TextureMirror.get(glName(atlas));
      t.ticks++;
      if (e == null) {
         t.arcMismatch++;
         t.first = "block atlas not mirrored";
      } else {
         int[][] glLevels = null;
         if (gl) {
            glLevels = new int[e.levels][];
            int prev = TextureMirror.glBoundNow();
            GlStateManager.bindTexture(e.name);

            for (int l = 0; l < e.levels; l++) {
               int[] p = glLevel(l, Math.max(1, e.width >> l), Math.max(1, e.height >> l));
               glLevels[l] = p == null ? null : (int[])p.clone();
            }

            GlStateManager.bindTexture(prev);
         }

         for (C_74688326 s : ((TextureMapTexMirrorAccessor)atlas).aetheris$texMirrorAnimated()) {
            int[][] want = expectedFrame(s);
            if (want != null) {
               t.sprites++;
               int[][] last = t.lastFrame.put(s, want);
               if (last != null && last != want) {
                  t.frameChanges++;
               }

               for (int l = 0; l < Math.min(want.length, e.levels); l++) {
                  int w = s.m_84112139() >> l;
                  int h = s.m_32165798() >> l;
                  int x = s.m_13377709() >> l;
                  int y = s.m_57418196() >> l;
                  if (w > 0 && h > 0 && want[l] != null && want[l].length >= w * h) {
                     t.regions++;
                     int[] a = arcRegion(arc, e.handle, l, x, y, w, h);
                     if (a == null || !same(want[l], a, w * h)) {
                        t.arcMismatch++;
                        if (t.first == null) {
                           t.first = "D3D11 " + s.m_27627210() + " level " + l + (a == null ? ": read failed" : ": texels differ");
                        }
                     }

                     if (glLevels != null) {
                        int[] g = glLevels[l];
                        int lw = Math.max(1, e.width >> l);
                        boolean ok = g != null;

                        for (int r = 0; ok && r < h; r++) {
                           for (int c = 0; c < w; c++) {
                              if (g[(y + r) * lw + x + c] != want[l][r * w + c]) {
                                 ok = false;
                                 break;
                              }
                           }
                        }

                        if (!ok) {
                           t.glMismatch++;
                           if (t.first == null) {
                              t.first = "GL " + s.m_27627210() + " level " + l + ": texels differ";
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   private static boolean same(int[] a, int[] b, int n) {
      for (int i = 0; i < n; i++) {
         if (a[i] != b[i]) {
            return false;
         }
      }

      return true;
   }

   static String checkLightmap(Minecraft mc, ArcRenderer arc, boolean gl) {
      C_66554568 lm = ((EntityRendererD3d11FrameAccessor)mc.f_19113424).aetheris$d3d11Lightmap();
      int[] want = lm.m_64648215();
      TextureMirror.Entry e = TextureMirror.get(glName(lm));
      if (e == null) {
         return "lightmap not mirrored";
      } else {
         int[] a = arcRegion(arc, e.handle, 0, 0, 0, e.width, e.height);
         if (a != null && same(want, a, want.length)) {
            if (gl) {
               int prev = TextureMirror.glBoundNow();
               GlStateManager.bindTexture(e.name);
               int[] g = glLevel(0, e.width, e.height);
               GlStateManager.bindTexture(prev);
               if (g == null || !same(want, g, want.length)) {
                  return "GL lightmap differs from EntityRenderer's colours";
               }
            }

            return null;
         } else {
            return "D3D11 lightmap differs from EntityRenderer's colours";
         }
      }
   }

   static List<String> loadTestTextures(Minecraft mc, File dir, String tag, int unicodePage) throws IOException {
      List<String> made = new ArrayList<>();
      BufferedImage skin = new BufferedImage(64, 32, 2);
      int seed = tag.hashCode();

      for (int y = 0; y < 32; y++) {
         for (int x = 0; x < 64; x++) {
            int v = x * 73856093 ^ y * 19349663 ^ seed;
            skin.setRGB(x, y, 0xFF000000 | v & 16777215);
         }
      }

      File png = new File(dir, "texmirror-skin-" + tag + ".png");
      ImageIO.write(skin, "png", png);
      C_63022874 download = new C_63022874(png, null, DefaultPlayerSkin.getDefaultSkinLegacy(), new C_68075090());
      C_22168528 skinLoc = new C_22168528("aetheris", "texmirror/skin_" + tag);
      mc.m_65924382().m_33729172(skinLoc, download);
      download.m_94041999();
      made.add(skinLoc + " GL " + glName(download));
      C_75568734 layered = new C_75568734("textures/entity/horse/horse_white.png", "textures/entity/horse/horse_markings_whitedots.png");
      C_22168528 layeredLoc = new C_22168528("aetheris", "texmirror/layered_" + tag);
      mc.m_65924382().m_33729172(layeredLoc, layered);
      made.add(layeredLoc + " GL " + glName(layered));
      C_66554568 dyn = new C_66554568(32, 32);
      int[] data = dyn.m_64648215();

      for (int i = 0; i < data.length; i++) {
         data[i] = 0xFF000000 | (int)(i * 2654435761L + seed & 16777215L);
      }

      dyn.m_43836065();
      C_22168528 dynLoc = mc.m_65924382().m_87114534("aetheris_texmirror_" + tag, dyn);
      made.add(dynLoc + " GL " + glName(dyn));
      C_22168528 page = new C_22168528(String.format(Locale.ROOT, "textures/font/unicode_page_%02x.png", unicodePage));
      mc.m_65924382().m_69671809(page);
      made.add(page + " GL " + glName(mc.m_65924382().m_17123242(page)));
      return made;
   }

   static void drawView(Minecraft mc, ArcRenderer arc, int width, int height) {
      if (arc != null && width >= 64 && height >= 64) {
         TextureMirror.flushSamplers();
         C_83717615 atlasTex = mc.m_62864302();
         TextureMirror.Entry atlas = TextureMirror.get(glName(atlasTex));
         if (atlas != null) {
            TextureMirrorCheck.ViewShot v = captureNext ? new TextureMirrorCheck.ViewShot() : null;
            int cw = Math.min(256, atlas.width);
            int ch = Math.min(256, atlas.height);
            int cx = width - 8 - cw;
            int cy = 8;
            C_74688326 s = atlasTex.m_09307214("minecraft:blocks/lava_still");
            int sw = s.m_84112139() * 8;
            int sh = s.m_32165798() * 8;
            int sx = width - 8 - sw;
            int sy = cy + ch + 8;
            float aw = atlas.width;
            float ah = atlas.height;
            if (arc.uiBegin(width, height, atlas.handle, 0)) {
               arc.uiQuad(cx, cy, cx + cw, cy + ch, 0.0F, 0.0F, cw / aw, ch / ah, -1);
               arc.uiQuad(
                  sx,
                  sy,
                  sx + sw,
                  sy + sh,
                  s.m_13377709() / aw,
                  s.m_57418196() / ah,
                  (s.m_13377709() + s.m_84112139()) / aw,
                  (s.m_57418196() + s.m_32165798()) / ah,
                  -1
               );
               arc.uiEnd();
               if (v != null) {
                  v.cropX = cx;
                  v.cropY = cy;
                  v.cropW = cw;
                  v.cropH = ch;
                  v.crop = cpu(arc, atlas.handle, 0, 0, cw, ch);
                  v.spriteX = sx;
                  v.spriteY = sy;
                  v.spriteW = s.m_84112139();
                  v.spriteH = s.m_32165798();
                  v.sprite = cpu(arc, atlas.handle, s.m_13377709(), s.m_57418196(), s.m_84112139(), s.m_32165798());
                  v.spriteName = s.m_27627210();
               }
            }

            C_66554568 lmTex = ((EntityRendererD3d11FrameAccessor)mc.f_19113424).aetheris$d3d11Lightmap();
            TextureMirror.Entry lm = TextureMirror.get(glName(lmTex));
            if (lm != null) {
               int lw = lm.width * 8;
               int lh = lm.height * 8;
               int lx = sx - 8 - lw;
               if (arc.uiBegin(width, height, lm.handle, 0)) {
                  arc.uiQuad(lx, sy, lx + lw, sy + lh, 0.0F, 0.0F, 1.0F, 1.0F, -1);
                  arc.uiEnd();
                  if (v != null) {
                     v.lightX = lx;
                     v.lightY = sy;
                     v.lightW = lm.width;
                     v.lightH = lm.height;
                     v.light = cpu(arc, lm.handle, 0, 0, lm.width, lm.height);
                  }
               }
            }

            if (v != null) {
               captured = v;
               captureNext = false;
            }
         }
      }
   }

   private static int[] cpu(ArcRenderer arc, int handle, int x, int y, int w, int h) {
      int[] out = new int[w * h];
      return arc.textureRead(handle, 0, x, y, w, h, out, false) ? out : null;
   }

   static String verifyView(BufferedImage img, TextureMirrorCheck.ViewShot v, long[] counts) {
      String first = null;
      first = part(img, v.crop, v.cropX, v.cropY, v.cropW, v.cropH, 1, counts, 0, first, "atlas crop");
      first = part(img, v.sprite, v.spriteX, v.spriteY, v.spriteW, v.spriteH, 8, counts, 2, first, v.spriteName);
      return part(img, v.light, v.lightX, v.lightY, v.lightW, v.lightH, 8, counts, 4, first, "lightmap");
   }

   private static String part(BufferedImage img, int[] texels, int x0, int y0, int w, int h, int scale, long[] counts, int at, String first, String what) {
      if (texels == null) {
         return first == null ? what + ": not captured" : first;
      } else {
         for (int ty = 0; ty < h; ty++) {
            for (int tx = 0; tx < w; tx++) {
               int t = texels[ty * w + tx];
               if (t >>> 24 == 255) {
                  int px = x0 + tx * scale + scale / 2;
                  int py = y0 + ty * scale + scale / 2;
                  if (px < img.getWidth() && py < img.getHeight()) {
                     counts[at]++;
                     int p = img.getRGB(px, py) & 16777215;
                     if (p != (t & 16777215)) {
                        counts[at + 1]++;
                        if (first == null) {
                           first = String.format(Locale.ROOT, "%s texel (%d,%d): image #%06X, texture #%06X", what, tx, ty, p, t & 16777215);
                        }
                     }
                  }
               }
            }
         }

         return first;
      }
   }

   static final class Anim {
      long ticks;
      long sprites;
      long regions;
      long arcMismatch;
      long glMismatch;
      long frameChanges;
      String first;
      private final Map<C_74688326, int[][]> lastFrame = new IdentityHashMap<>();
   }

   static final class Diff {
      int levels;
      long texels;
      long differing;
      String first;
      String params;
   }

   static final class ViewShot {
      int cropX;
      int cropY;
      int cropW;
      int cropH;
      int[] crop;
      int spriteX;
      int spriteY;
      int spriteW;
      int spriteH;
      int[] sprite;
      int lightX;
      int lightY;
      int lightW;
      int lightH;
      int[] light;
      String spriteName;
   }
}
