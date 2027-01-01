package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.gui.HudKeep;
import dev.aetheris.mc189.video.MipmapFilter;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.renderer.GlStateManager;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class TextureMirror {
   static final int GL_TEXTURE_2D = 3553;
   private static final int MAG_FILTER = 10240;
   private static final int MIN_FILTER = 10241;
   private static final int WRAP_S = 10242;
   private static final int WRAP_T = 10243;
   private static final int MIN_LOD = 33082;
   private static final int MAX_LOD = 33083;
   private static final int BASE_LEVEL = 33084;
   private static final int MAX_LEVEL = 33085;
   private static final int LOD_BIAS = 34049;
   private static final int MAX_ANISOTROPY = 34046;
   private static final int NEAREST = 9728;
   private static final int LINEAR = 9729;
   private static final int NEAREST_MIPMAP_NEAREST = 9984;
   private static final int LINEAR_MIPMAP_NEAREST = 9985;
   private static final int NEAREST_MIPMAP_LINEAR = 9986;
   private static final int LINEAR_MIPMAP_LINEAR = 9987;
   private static final int REPEAT = 10497;
   private static final int CLAMP = 10496;
   private static final int CLAMP_TO_BORDER = 33069;
   private static final int CLAMP_TO_EDGE = 33071;
   static final int GL_BGRA = 32993;
   static final int GL_UNSIGNED_INT_8_8_8_8_REV = 33639;
   private static final int GL_RGBA = 6408;
   private static final int UNITS = 32;
   private static final int POOL = 256;
   private static final int MAX_RECTS = 1024;
   public static boolean active;
   private static final boolean HUD_KEEP = Opt.hudKeepRequested();
   public static boolean glOff;
   private static boolean glForced;
   private static ArcRenderer arc;
   private static TextureMirror.Entry[] table = new TextureMirror.Entry[1024];
   private static final Map<Integer, TextureMirror.Entry> far = new HashMap<>();
   private static final Set<Integer> deletedNames = new HashSet<>();
   private static final int TABLE_MAX = 1048576;
   private static final int[] glBound = new int[32];
   private static final int[] bound = new int[32];
   private static int unit;
   private static final List<TextureMirror.Entry> samplerDirty = new ArrayList<>();
   private static final List<TextureMirror.Entry> glDirty = new ArrayList<>();
   private static int[] deferredDeletes = new int[64];
   private static int deferredCount;
   private static final int[] pool = new int[256];
   private static int poolSize;
   private static IntBuffer poolBuffer;
   private static int[] scratch = new int[0];
   private static IntBuffer scratchBuffer;
   static long allocs;
   static long frees;
   static long live;
   static long liveBytes;
   static long allocFailures;
   static long uploads;
   static long uploadBytes;
   static long uploadFailures;
   static long uploadNs;
   static long samplerPushes;
   static long samplerNs;
   static long glOffUploads;
   static long glOffParams;
   static long glOffBinds;
   static long glOffAllocs;
   static long glOffDeletes;
   static long poolTaken;
   static long poolMisses;
   static long glFallbacks;
   static long resyncs;
   static long resyncNs;
   static long resyncTextures;
   static long resyncBytes;
   static long unknownParams;
   static long glOnlyWrites;
   private static boolean warnedAlloc;
   private static boolean warnedUpload;

   private TextureMirror() {
   }

   static void init(ArcRenderer renderer) {
      int probe;
      try {
         probe = renderer.textureAlloc(1, 1, 1);
      } catch (RuntimeException var3) {
         probe = -1;
      }

      if (probe <= 0) {
         AetherisClient.LOGGER.warn("[texmirror] ARC {} has no texture mirroring (ABI 6): off, textures stay GL-only", renderer.backendId());
      } else {
         renderer.destroyTexture(probe);
         arc = renderer;
         active = true;
         refillPool();
         AetherisClient.LOGGER.info("[texmirror] mirroring TextureUtil textures into ARC ({}); GL name pool {}", renderer.backendId(), 256);
      }
   }

   static void shutdown() {
      active = false;
      glOff = false;
      arc = null;
      table = new TextureMirror.Entry[1];
      far.clear();
      samplerDirty.clear();
      glDirty.clear();
   }

   static TextureMirror.Entry get(int name) {
      if (name > 0 && name < table.length) {
         return table[name];
      } else {
         return name >= table.length ? far.get(name) : null;
      }
   }

   private static void put(int name, TextureMirror.Entry e) {
      if (name > 0) {
         if (name >= table.length && name < 1048576) {
            int n = table.length;

            while (n <= name) {
               n <<= 1;
            }

            TextureMirror.Entry[] t = new TextureMirror.Entry[n];
            System.arraycopy(table, 0, t, 0, table.length);
            table = t;
         }

         if (name < table.length) {
            table[name] = e;
         } else if (e == null) {
            far.remove(name);
         } else {
            far.put(name, e);
         }
      }
   }

   static List<TextureMirror.Entry> entries() {
      List<TextureMirror.Entry> out = new ArrayList<>();

      for (TextureMirror.Entry e : table) {
         if (e != null) {
            out.add(e);
         }
      }

      out.addAll(far.values());
      return out;
   }

   static int glBoundNow() {
      return glBound[unit];
   }

   public static int boundNow() {
      return bound[unit];
   }

   static boolean deletedByVanilla(int name) {
      return deletedNames.contains(name);
   }

   public static int[] readBase(int glName, int[] info) {
      TextureMirror.Entry e = get(glName);
      if (e != null && arc != null && !e.broken && e.width > 0 && e.height > 0 && e.width <= 4096 && e.height <= 4096) {
         int[] px = new int[e.width * e.height];
         if (!arc.textureRead(e.handle, 0, 0, 0, e.width, e.height, px, false)) {
            return null;
         } else {
            info[0] = e.width;
            info[1] = e.height;
            info[2] = e.minFilter;
            info[3] = e.magFilter;
            return px;
         }
      } else {
         return null;
      }
   }

   public static int handleOf(int glName) {
      TextureMirror.Entry e = get(glName);
      return e == null ? 0 : e.handle;
   }

   public static void glBind(int name) {
      glBound[unit] = name;
      bound[unit] = name;
   }

   static int unitIndex() {
      return unit;
   }

   static void restoreUnit(int u) {
      unit = u;
   }

   public static void glUnit(int textureEnum) {
      int u = textureEnum - 33984;
      if (u >= 0 && u < 32) {
         unit = u;
      }
   }

   public static int genTexture() {
      if (glOff) {
         if (poolSize > 0) {
            poolTaken++;
            return pool[--poolSize];
         }

         poolMisses++;
         glFallbacks++;
      }

      return GlStateManager.generateTexture();
   }

   private static void forget(int name) {
      if (HUD_KEEP) {
         HudKeep.changed();
      }

      if (active) {
         deletedNames.add(name);
      }

      TextureMirror.Entry e = get(name);
      if (e != null) {
         destroy(e);
      }

      for (int u = 0; u < 32; u++) {
         if (bound[u] == name) {
            bound[u] = 0;
         }
      }
   }

   public static void deletedAtGl(int name) {
      if (get(name) != null) {
         forget(name);
      }
   }

   public static void deleteTexture(int name) {
      TileKeep.changed();
      forget(name);
      if (glOff && !glForced && !CompatGl.glOff) {
         if (deferredCount == deferredDeletes.length) {
            int[] d = new int[deferredCount * 2];
            System.arraycopy(deferredDeletes, 0, d, 0, deferredCount);
            deferredDeletes = d;
         }

         deferredDeletes[deferredCount++] = name;
         glOffDeletes++;
      } else {
         for (int u = 0; u < 32; u++) {
            if (glBound[u] == name) {
               glBound[u] = 0;
            }
         }

         GlStateManager.deleteTexture(name);
      }
   }

   public static void bindTexture(int name) {
      if (glOff && get(name) != null && !CompatGl.glOff) {
         bound[unit] = name;
         glOffBinds++;
         EntityCapture.MAIN.boundWithoutGl(name);
      } else {
         if (glOff) {
            glFallbacks++;
         }

         GlStateManager.bindTexture(name);
      }
   }

   public static boolean allocInsteadOfGl(int name, int maxLevel, int width, int height) {
      if (!glOff) {
         return false;
      } else {
         TextureMirror.Entry e = create(name, maxLevel, width, height);
         if (e == null) {
            glFallbacks++;
            glForced = true;
            return false;
         } else {
            bound[unit] = name;
            e.glStaleAll = true;
            markGlDirty(e);
            glOffAllocs++;
            return true;
         }
      }
   }

   public static void allocated(int name, int maxLevel, int width, int height) {
      glForced = false;
      if (active && !glOff) {
         create(name, maxLevel, width, height);
      }
   }

   private static TextureMirror.Entry create(int name, int maxLevel, int width, int height) {
      deletedNames.remove(name);
      TextureMirror.Entry old = get(name);
      if (old != null) {
         destroy(old);
      }

      if (active && maxLevel >= 0 && width > 0 && height > 0) {
         int levels = maxLevel + 1;

         int handle;
         try {
            handle = arc.textureAlloc(width, height, levels);
         } catch (RuntimeException var8) {
            handle = -1;
         }

         if (handle <= 0) {
            allocFailures++;
            if (!warnedAlloc) {
               warnedAlloc = true;
               AetherisClient.LOGGER.warn("[texmirror] ARC refused a {}x{} texture with {} levels (GL name {}): not mirrored", width, height, levels, name);
            }

            return null;
         } else {
            TextureMirror.Entry e = new TextureMirror.Entry(name, handle, width, height, levels);
            arc.textureSetName(handle, name);
            e.maxLevel = maxLevel;
            e.minLod = 0.0F;
            e.maxLod = maxLevel;
            e.lodBias = 0.0F;
            put(name, e);
            allocs++;
            live++;
            liveBytes = liveBytes + bytes(e);
            markSamplerDirty(e);
            return e;
         }
      } else {
         return null;
      }
   }

   private static long bytes(TextureMirror.Entry e) {
      long b = 0L;

      for (int l = 0; l < e.levels; l++) {
         b += 4L * Math.max(1, e.width >> l) * Math.max(1, e.height >> l);
      }

      return b;
   }

   private static void destroy(TextureMirror.Entry e) {
      e.dead = true;
      put(e.name, null);
      frees++;
      live--;
      liveBytes = liveBytes - bytes(e);

      try {
         arc.destroyTexture(e.handle);
      } catch (RuntimeException var2) {
      }
   }

   public static void texParameteri(int target, int pname, int value) {
      if (target != 3553 || !param(pname, value, value)) {
         GL11.glTexParameteri(target, pname, value);
      }
   }

   public static void texParameterf(int target, int pname, float value) {
      if (target != 3553 || !param(pname, (int)value, value)) {
         if (pname == 34046) {
            if (!MipmapFilter.glAnisotropic()) {
               return;
            }

            value = Math.min(value, MipmapFilter.glMaxAnisotropy());
         }

         GL11.glTexParameterf(target, pname, value);
      }
   }

   public static float parameter(int pname) {
      TextureMirror.Entry e = get(bound[unit]);
      float var10000;
      if (e == null) {
         var10000 = Float.NaN;
      } else {
         switch (pname) {
            case 10240:
               var10000 = e.magFilter;
               break;
            case 10241:
               var10000 = e.minFilter;
               break;
            case 34046:
               var10000 = e.anisotropy;
               break;
            default:
               var10000 = Float.NaN;
         }
      }

      return var10000;
   }

   private static boolean param(int pname, int i, float f) {
      TextureMirror.Entry e = get(bound[unit]);
      if (e == null) {
         if (glOff) {
            glFallbacks++;
         }

         return false;
      } else {
         boolean sampler = true;
         switch (pname) {
            case 10240:
               e.magFilter = i;
               break;
            case 10241:
               e.minFilter = i;
               break;
            case 10242:
               e.wrapS = i;
               break;
            case 10243:
               e.wrapT = i;
               break;
            case 33082:
               e.minLod = f;
               break;
            case 33083:
               e.maxLod = f;
               break;
            case 33084:
               e.baseLevel = i;
               sampler = false;
               break;
            case 33085:
               e.maxLevel = i;
               sampler = false;
               break;
            case 34046:
               if (e.anisotropy == f) {
                  return true;
               }

               e.anisotropy = f;
               markSamplerDirty(e);
               if (glOff) {
                  e.glStaleParams = true;
                  markGlDirty(e);
                  glOffParams++;
                  return true;
               }

               return false;
            case 34049:
               e.lodBias = f;
               break;
            default:
               unknownParams++;
               if (glOff) {
                  glFallbacks++;
               }

               return false;
         }

         if (sampler) {
            markSamplerDirty(e);
         }

         if (glOff) {
            e.glStaleParams = true;
            markGlDirty(e);
            glOffParams++;
            return true;
         } else {
            return false;
         }
      }
   }

   public static void subImage(int target, int level, int x, int y, int width, int height, int format, int type, IntBuffer pixels) {
      TextureMirror.Entry e = target == 3553 ? get(bound[unit]) : null;
      if (e != null && !e.broken) {
         if (format == 32993 && type == 33639 && upload(e, level, x, y, width, height, pixels)) {
            if (glOff) {
               addRect(e, level, x, y, width, height);
               glOffUploads++;
               return;
            }
         } else {
            e.broken = true;
         }
      }

      if (glOff) {
         glFallbacks++;
      }

      GL11.glTexSubImage2D(target, level, x, y, width, height, format, type, pixels);
   }

   private static boolean upload(TextureMirror.Entry e, int level, int x, int y, int width, int height, IntBuffer pixels) {
      long t0 = System.nanoTime();

      boolean ok;
      try {
         ok = level < e.levels && arc.textureUpload(e.handle, level, x, y, width, height, pixels);
      } catch (RuntimeException var11) {
         ok = false;
      }

      uploadNs = uploadNs + (System.nanoTime() - t0);
      if (ok) {
         uploads++;
         uploadBytes += 4L * width * height;
         e.uploads++;
      } else {
         uploadFailures++;
         if (!warnedUpload) {
            warnedUpload = true;
            AetherisClient.LOGGER
               .warn(
                  "[texmirror] ARC refused an upload to GL texture {} (level {}, {},{} {}x{} of {}x{}, {} levels): its mirror is stale from now on",
                  e.name,
                  level,
                  x,
                  y,
                  width,
                  height,
                  e.width,
                  e.height,
                  e.levels
               );
         }
      }

      return ok;
   }

   public static void copyTexSubImage(int target, int level, int xoffset, int yoffset, int x, int y, int width, int height) {
      TextureMirror.Entry e = target == 3553 ? get(bound[unit]) : null;
      if (CompatGl.glOff) {
         GL11.glCopyTexSubImage2D(target, level, xoffset, yoffset, x, y, width, height);
      } else {
         if (e != null) {
            e.glOnlyContent = true;
         }

         glOnlyWrites++;
         GL11.glCopyTexSubImage2D(target, level, xoffset, yoffset, x, y, width, height);
      }
   }

   private static void markSamplerDirty(TextureMirror.Entry e) {
      if (!e.inSamplerDirty) {
         e.inSamplerDirty = true;
         samplerDirty.add(e);
      }
   }

   static int samplerState(TextureMirror.Entry e) {
      int s = switch (e.minFilter) {
         case 9729 -> 1;
         case 9984 -> 4;
         case 9985 -> 5;
         case 9986 -> 8;
         case 9987 -> 9;
         default -> 0;
      };
      if (e.magFilter == 9729) {
         s |= 2;
      }

      if (clamps(e.wrapS)) {
         s |= 16;
      }

      if (clamps(e.wrapT)) {
         s |= 32;
      }

      if (e.anisotropy >= 2.0F) {
         int log2 = Math.min(4, 31 - Integer.numberOfLeadingZeros((int)Math.min(16.0F, e.anisotropy)));
         s |= log2 << 6;
      }

      return s;
   }

   public static float[] recordedFilters(int name) {
      TextureMirror.Entry e = get(name);
      return e == null ? null : new float[]{e.minFilter, e.anisotropy};
   }

   public static int pushedSamplerState(int name) {
      TextureMirror.Entry e = get(name);
      return e == null ? -1 : e.pushedState;
   }

   private static boolean clamps(int wrap) {
      return wrap == 10496 || wrap == 33071 || wrap == 33069;
   }

   public static void flushSamplers() {
      if (!samplerDirty.isEmpty()) {
         long t0 = System.nanoTime();
         int i = 0;

         for (int n = samplerDirty.size(); i < n; i++) {
            TextureMirror.Entry e = samplerDirty.get(i);
            e.inSamplerDirty = false;
            if (!e.dead) {
               int s = samplerState(e);
               if (s != e.pushedState || e.minLod != e.pushedMinLod || e.maxLod != e.pushedMaxLod || e.lodBias != e.pushedBias) {
                  try {
                     arc.textureSampler(e.handle, s, e.minLod, e.maxLod, e.lodBias);
                  } catch (RuntimeException var7) {
                  }

                  e.pushedState = s;
                  e.pushedMinLod = e.minLod;
                  e.pushedMaxLod = e.maxLod;
                  e.pushedBias = e.lodBias;
                  samplerPushes++;
               }
            }
         }

         samplerDirty.clear();
         samplerNs = samplerNs + (System.nanoTime() - t0);
      }
   }

   private static void markGlDirty(TextureMirror.Entry e) {
      if (!CompatGl.glOff) {
         if (!e.inGlDirty) {
            e.inGlDirty = true;
            glDirty.add(e);
         }
      }
   }

   private static void addRect(TextureMirror.Entry e, int level, int x, int y, int w, int h) {
      if (!e.glStaleAll && !CompatGl.glOff) {
         markGlDirty(e);
         long[] r = e.rects;

         for (int i = 0; i < e.rectCount; i++) {
            long o = r[i];
            int ol = (int)(o >>> 58);
            int ox = (int)(o >>> 44) & 16383;
            int oy = (int)(o >>> 30) & 16383;
            int ow = (int)(o >>> 15) & 32767;
            int oh = (int)o & 32767;
            if (ol == level && x >= ox && y >= oy && x + w <= ox + ow && y + h <= oy + oh) {
               return;
            }
         }

         if (e.rectCount == 1024) {
            e.glStaleAll = true;
            e.rectCount = 0;
         } else {
            if (r == null || e.rectCount == r.length) {
               long[] n = new long[r == null ? 8 : r.length * 2];
               if (r != null) {
                  System.arraycopy(r, 0, n, 0, e.rectCount);
               }

               e.rects = n;
               r = n;
            }

            r[e.rectCount++] = (long)level << 58 | (long)x << 44 | (long)y << 30 | (long)w << 15 | h;
         }
      }
   }

   static void setGlOff(boolean off) {
      if (active && off != glOff) {
         glOff = off;
         if (!off) {
            resyncGl();
         }
      }
   }

   private static void resyncGl() {
      if (deferredCount == 0 && glDirty.isEmpty() && poolSize == 256) {
         System.arraycopy(glBound, 0, bound, 0, 32);
      } else {
         long t0 = System.nanoTime();
         int prev = glBound[unit];

         for (int i = 0; i < deferredCount; i++) {
            int name = deferredDeletes[i];

            for (int u = 0; u < 32; u++) {
               if (glBound[u] == name) {
                  glBound[u] = 0;
               }
            }

            if (prev == name) {
               prev = 0;
            }

            GlStateManager.deleteTexture(name);
         }

         deferredCount = 0;
         int textures = 0;
         int i = 0;

         for (int n = glDirty.size(); i < n; i++) {
            TextureMirror.Entry e = glDirty.get(i);
            e.inGlDirty = false;
            if (!e.dead) {
               textures++;
               if (e.glStaleAll) {
                  GlStateManager.deleteTexture(e.name);

                  for (int ux = 0; ux < 32; ux++) {
                     if (glBound[ux] == e.name) {
                        glBound[ux] = 0;
                     }
                  }

                  GlStateManager.bindTexture(e.name);
                  GL11.glTexParameteri(3553, 33085, e.levels - 1);
                  GL11.glTexParameterf(3553, 33082, 0.0F);
                  GL11.glTexParameterf(3553, 33083, e.levels - 1);
                  GL11.glTexParameterf(3553, 34049, 0.0F);

                  for (int l = 0; l < e.levels; l++) {
                     GL11.glTexImage2D(3553, l, 6408, e.width >> l, e.height >> l, 0, 32993, 33639, (IntBuffer)null);
                  }

                  for (int l = 0; l < e.levels; l++) {
                     replay(e, l, 0, 0, Math.max(1, e.width >> l), Math.max(1, e.height >> l));
                  }

                  e.glStaleParams = true;
               } else {
                  GlStateManager.bindTexture(e.name);

                  for (int r = 0; r < e.rectCount; r++) {
                     long o = e.rects[r];
                     replay(e, (int)(o >>> 58), (int)(o >>> 44) & 16383, (int)(o >>> 30) & 16383, (int)(o >>> 15) & 32767, (int)o & 32767);
                  }
               }

               if (e.glStaleParams) {
                  GL11.glTexParameteri(3553, 10241, e.minFilter);
                  GL11.glTexParameteri(3553, 10240, e.magFilter);
                  GL11.glTexParameteri(3553, 10242, e.wrapS);
                  GL11.glTexParameteri(3553, 10243, e.wrapT);
                  GL11.glTexParameterf(3553, 33082, e.minLod);
                  GL11.glTexParameterf(3553, 33083, e.maxLod);
                  GL11.glTexParameterf(3553, 34049, e.lodBias);
                  GL11.glTexParameteri(3553, 33084, e.baseLevel);
                  GL11.glTexParameteri(3553, 33085, e.maxLevel);
                  if (MipmapFilter.glAnisotropic()) {
                     GL11.glTexParameterf(3553, 34046, Math.min(e.anisotropy, MipmapFilter.glMaxAnisotropy()));
                  }
               }

               e.glStaleAll = false;
               e.glStaleParams = false;
               e.rectCount = 0;
            }
         }

         glDirty.clear();
         GlStateManager.bindTexture(prev);
         System.arraycopy(glBound, 0, bound, 0, 32);
         refillPool();
         resyncs++;
         resyncTextures += textures;
         resyncNs = resyncNs + (System.nanoTime() - t0);
      }
   }

   private static void replay(TextureMirror.Entry e, int level, int x, int y, int w, int h) {
      int n = w * h;
      if (scratch.length < n) {
         scratch = new int[n];
         scratchBuffer = BufferUtils.createIntBuffer(n);
      }

      if (!arc.textureRead(e.handle, level, x, y, w, h, scratch, false)) {
         AetherisClient.LOGGER.warn("[texmirror] could not read GL texture {} level {} back from ARC: GL keeps stale texels", e.name, level);
      } else {
         IntBuffer b = scratchBuffer;
         b.clear();
         b.put(scratch, 0, n);
         b.flip();
         GL11.glTexSubImage2D(3553, level, x, y, w, h, 32993, 33639, b);
         resyncBytes += 4L * n;
      }
   }

   private static void refillPool() {
      int need = 256 - poolSize;
      if (need > 0) {
         if (poolBuffer == null) {
            poolBuffer = BufferUtils.createIntBuffer(256);
         }

         poolBuffer.clear();
         poolBuffer.limit(need);
         GL11.glGenTextures(poolBuffer);

         for (int i = 0; i < need; i++) {
            pool[poolSize++] = poolBuffer.get(i);
         }
      }
   }

   static TextureMirror.Stats stats() {
      TextureMirror.Stats s = new TextureMirror.Stats();
      s.allocs = allocs;
      s.frees = frees;
      s.live = live;
      s.liveBytes = liveBytes;
      s.uploads = uploads;
      s.uploadBytes = uploadBytes;
      s.uploadFailures = uploadFailures;
      s.uploadNs = uploadNs;
      s.samplerPushes = samplerPushes;
      s.samplerNs = samplerNs;
      s.glOffUploads = glOffUploads;
      s.glOffParams = glOffParams;
      s.glOffBinds = glOffBinds;
      s.glOffAllocs = glOffAllocs;
      s.glOffDeletes = glOffDeletes;
      s.poolTaken = poolTaken;
      s.poolMisses = poolMisses;
      s.glFallbacks = glFallbacks;
      s.resyncs = resyncs;
      s.resyncNs = resyncNs;
      s.resyncTextures = resyncTextures;
      s.resyncBytes = resyncBytes;
      return s;
   }

   static String describe(TextureMirror.Stats a, TextureMirror.Stats b, double seconds, long frames) {
      double f = Math.max(1L, frames);
      return String.format(
         Locale.ROOT,
         "textures live %d (%.1f MiB), uploads %.0f/s (%.1f KiB/s), mirror CPU %.2f us/frame (uploads %.2f + samplers %.2f), GL off: uploads %d, params %d, binds %d, allocs %d, deletes %d, GL fallbacks %d, resyncs %d (%d textures, %.1f KiB, %.2f ms)",
         b.live,
         b.liveBytes / 1048576.0,
         (b.uploads - a.uploads) / seconds,
         (b.uploadBytes - a.uploadBytes) / 1024.0 / seconds,
         (b.uploadNs - a.uploadNs + (b.samplerNs - a.samplerNs)) / 1000.0 / f,
         (b.uploadNs - a.uploadNs) / 1000.0 / f,
         (b.samplerNs - a.samplerNs) / 1000.0 / f,
         b.glOffUploads - a.glOffUploads,
         b.glOffParams - a.glOffParams,
         b.glOffBinds - a.glOffBinds,
         b.glOffAllocs - a.glOffAllocs,
         b.glOffDeletes - a.glOffDeletes,
         b.glFallbacks - a.glFallbacks,
         b.resyncs - a.resyncs,
         b.resyncTextures - a.resyncTextures,
         (b.resyncBytes - a.resyncBytes) / 1024.0,
         (b.resyncNs - a.resyncNs) / 1000000.0
      );
   }

   static final class Entry {
      final int name;
      final int handle;
      final int width;
      final int height;
      final int levels;
      int minFilter = 9986;
      int magFilter = 9729;
      int wrapS = 10497;
      int wrapT = 10497;
      float minLod = -1000.0F;
      float maxLod = 1000.0F;
      float lodBias;
      int baseLevel;
      int maxLevel = 1000;
      float anisotropy = 1.0F;
      int pushedState = -1;
      float pushedMinLod = Float.NaN;
      float pushedMaxLod = Float.NaN;
      float pushedBias = Float.NaN;
      boolean dead;
      boolean inSamplerDirty;
      boolean inGlDirty;
      boolean glStaleAll;
      boolean glStaleParams;
      long[] rects;
      int rectCount;
      boolean glOnlyContent;
      boolean broken;
      long uploads;

      Entry(int name, int handle, int width, int height, int levels) {
         this.name = name;
         this.handle = handle;
         this.width = width;
         this.height = height;
         this.levels = levels;
      }
   }

   static final class Stats {
      long allocs;
      long frees;
      long live;
      long liveBytes;
      long uploads;
      long uploadBytes;
      long uploadFailures;
      long uploadNs;
      long samplerPushes;
      long samplerNs;
      long glOffUploads;
      long glOffParams;
      long glOffBinds;
      long glOffAllocs;
      long glOffDeletes;
      long poolTaken;
      long poolMisses;
      long glFallbacks;
      long resyncs;
      long resyncNs;
      long resyncTextures;
      long resyncBytes;
   }
}
