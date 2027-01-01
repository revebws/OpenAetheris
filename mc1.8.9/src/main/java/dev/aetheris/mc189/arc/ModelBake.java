package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.mc189.perf.mixin.arcentity.ModelBoxAccessor;
import dev.aetheris.mc189.skin3d.Plates;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_41102159;
import net.minecraft.unmapped.C_67186370;
import net.minecraft.unmapped.C_85259637;
import net.minecraft.unmapped.C_86833787;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_92437228;
import net.minecraft.unmapped.C_93816630;
import net.minecraft.unmapped.C_94584382;
import net.minecraft.unmapped.C_94760802;
import net.minecraft.unmapped.C_98888256;

final class ModelBake {
   private static ArcEntity arc;
   private static int gen = 1;
   private static ByteBuffer buf = ByteBuffer.allocateDirect(8192).order(ByteOrder.nativeOrder());
   private static final List<Integer> HANDLES = new ArrayList<>();
   private static final IdentityHashMap<C_41102159, ModelBake.ItemMeshes> ITEMS = new IdentityHashMap<>();
   static long creates;
   private static int changes;
   private static IdentityHashMap<C_41102159, Integer> helperItems = new IdentityHashMap<>();
   private static IdentityHashMap<C_41102159, Integer> helperWhite = new IdentityHashMap<>();
   private static int helperItemsAt = -1;
   private static final String COLOUR_METHOD = colourMethod();
   private static final ClassValue<Boolean> PLAIN_COLOUR = new ClassValue<Boolean>() {
      protected Boolean computeValue(Class<?> type) {
         if (ModelBake.COLOUR_METHOD == null) {
            return false;
         } else {
            for (Class<?> c = type; c != null && c != C_98888256.class; c = c.getSuperclass()) {
               try {
                  c.getDeclaredMethod(ModelBake.COLOUR_METHOD, C_88708284.class, int.class);
                  return false;
               } catch (NoSuchMethodException var4) {
               }
            }

            return true;
         }
      }
   };
   private static final C_28786548[] FACINGS = C_28786548.values();
   private static int[] tintScratch = new int[4];

   private ModelBake() {
   }

   static void start(ArcEntity a) {
      arc = a;
      gen++;
      changes++;
   }

   static int generation() {
      return gen;
   }

   static int changes() {
      return changes;
   }

   static int baked(C_94760802 m) {
      ArcModelPart p = (ArcModelPart)m;
      return p.aetheris$arcGen() == gen ? p.aetheris$arcModel() : -1;
   }

   static void syncHelper() {
      if (helperItemsAt != changes) {
         helperItemsAt = changes;
         IdentityHashMap<C_41102159, Integer> m = new IdentityHashMap<>();
         IdentityHashMap<C_41102159, Integer> w = new IdentityHashMap<>();

         for (Entry<C_41102159, ModelBake.ItemMeshes> e : ITEMS.entrySet()) {
            ModelBake.ItemMeshes v = e.getValue();
            if (v.count != 0) {
               if (v.tintIndices == null) {
                  m.put(e.getKey(), v.handles[0]);
               } else {
                  for (int i = 0; i < v.count; i++) {
                     if (white(v.tints[i], v.tintIndices.length)) {
                        w.put(e.getKey(), v.handles[i]);
                        break;
                     }
                  }
               }
            }
         }

         helperItems = m;
         helperWhite = w;
      }
   }

   private static boolean white(int[] tints, int n) {
      for (int i = 0; i < n; i++) {
         if (tints[i] != -1) {
            return false;
         }
      }

      return true;
   }

   static int helperItem(C_41102159 model, C_88708284 stack) {
      Integer h = helperItems.get(model);
      if (h != null) {
         return h;
      } else {
         h = helperWhite.get(model);
         return h != null && PLAIN_COLOUR.get(stack.m_23235460().getClass()) ? h : -1;
      }
   }

   private static String colourMethod() {
      String name = null;

      for (Method m : C_98888256.class.getDeclaredMethods()) {
         Class<?>[] p = m.getParameterTypes();
         if (m.getReturnType() == int.class && p.length == 2 && p[0] == C_88708284.class && p[1] == int.class && !Modifier.isStatic(m.getModifiers())) {
            if (name != null) {
               return null;
            }

            name = m.getName();
         }
      }

      return name;
   }

   static void releaseAll() {
      ArcEntity a = arc;
      if (a != null) {
         for (int h : HANDLES) {
            a.releaseModel(h);
         }
      }

      HANDLES.clear();
      ITEMS.clear();
      gen++;
      changes++;
      InstanceGroups.clear();
   }

   static void releaseItems() {
      ArcEntity a = arc;

      for (ModelBake.ItemMeshes m : ITEMS.values()) {
         for (int i = 0; i < m.count; i++) {
            if (a != null && m.handles[i] > 0) {
               a.releaseModel(m.handles[i]);
            }

            HANDLES.remove(Integer.valueOf(m.handles[i]));
         }
      }

      ITEMS.clear();
      changes++;
      InstanceGroups.clear();
   }

   static void stop() {
      arc = null;
      HANDLES.clear();
      ITEMS.clear();
      gen++;
      changes++;
      InstanceGroups.clear();
   }

   static int part(C_94760802 m, float scale) {
      ArcModelPart p = (ArcModelPart)m;
      if (p.aetheris$arcGen() == gen) {
         return p.aetheris$arcModel();
      } else {
         int h = bakePart(m, scale);
         if (h >= 0) {
            p.aetheris$setArcModel(h, gen);
            changes++;
         }

         return h;
      }
   }

   static int pairedPart(C_94760802 m, float scale, CapFastPart.PartMemo q, int own) {
      if (q.pairedGen == gen && q.pairedFor == own) {
         return q.pairedModel;
      } else {
         int h = bakePart(m, scale, 4);
         if (h >= 0) {
            q.pairedModel = h;
            q.pairedGen = gen;
            q.pairedFor = own;
         }

         return h;
      }
   }

   static void free(C_94760802 m) {
      if (m instanceof ArcModelPart p && p.aetheris$arcGen() == gen) {
         release(p.aetheris$arcModel());
         p.aetheris$setArcModel(0, gen - 1);
      }

      if (m instanceof CapFastPart c) {
         CapFastPart.PartMemo q = c.aetheris$capMemo();
         if (q.pairedGen == gen) {
            release(q.pairedModel);
            q.pairedGen = gen - 1;
         }
      }
   }

   private static void release(int handle) {
      if (handle > 0 && HANDLES.remove(Integer.valueOf(handle))) {
         if (arc != null) {
            arc.releaseModel(handle);
         }

         changes++;
      }
   }

   static int alive() {
      return HANDLES.size();
   }

   private static int bakePart(C_94760802 m, float scale) {
      return bakePart(m, scale, 0);
   }

   private static int bakePart(C_94760802 m, float scale, int requires) {
      List<C_67186370> boxes = m.f_14203554;
      int quads = 0;

      for (int b = 0; b < boxes.size(); b++) {
         if (boxes.get(b) instanceof Plates plates) {
            quads += plates.quads();
         } else {
            C_92437228[] qs = ((ModelBoxAccessor)boxes.get(b)).aetheris$quads();

            for (C_92437228 q : qs) {
               if (q.f_80781794.length != 4) {
                  return -1;
               }
            }

            quads += qs.length;
         }
      }

      if (quads == 0) {
         return 0;
      } else if (quads > 16384) {
         return -1;
      } else {
         ByteBuffer out = reserve(quads);

         for (int bx = 0; bx < boxes.size(); bx++) {
            if (boxes.get(bx) instanceof Plates plates) {
               plates.corners((x, y, z, u, vx, nx, ny, nz) -> vertex(out, x * scale, y * scale, z * scale, u, vx, normal(nx, ny, nz), -1, requires));
            } else {
               for (C_92437228 qx : ((ModelBoxAccessor)boxes.get(bx)).aetheris$quads()) {
                  C_86833787[] v = qx.f_80781794;
                  C_94584382 e1 = v[1].f_43016045.m_86833404(v[0].f_43016045);
                  C_94584382 e2 = v[1].f_43016045.m_86833404(v[2].f_43016045);
                  C_94584382 n = e2.m_19123419(e1).m_46481716();
                  int normal = normal((float)n.f_96140729, (float)n.f_95060918, (float)n.f_88390642);

                  for (int i = 0; i < 4; i++) {
                     C_94584382 p = v[i].f_43016045;
                     vertex(
                        out,
                        (float)(p.f_96140729 * scale),
                        (float)(p.f_95060918 * scale),
                        (float)(p.f_88390642 * scale),
                        v[i].f_28906906,
                        v[i].f_73934170,
                        normal,
                        -1,
                        requires
                     );
                  }
               }
            }
         }

         return create(out, quads);
      }
   }

   static int item(C_41102159 model, C_88708284 stack) {
      ModelBake.ItemMeshes m = ITEMS.get(model);
      if (m == null) {
         m = new ModelBake.ItemMeshes();
         m.tintIndices = tintIndices(model);
         ITEMS.put(model, m);
      }

      int[] tints = null;
      int nt = 0;
      if (m.tintIndices != null) {
         nt = m.tintIndices.length;
         if (tintScratch.length < nt) {
            tintScratch = new int[nt];
         }

         tints = tintScratch;

         for (int i = 0; i < nt; i++) {
            tints[i] = stack.m_23235460().m_73217034(stack, m.tintIndices[i]) | 0xFF000000;
         }
      }

      for (int i = 0; i < m.count; i++) {
         if (tints == null || Arrays.equals(tints, 0, nt, m.tints[i], 0, nt)) {
            return m.handles[i];
         }
      }

      if (m.count >= 16) {
         return -1;
      } else {
         if (tints != null) {
            tints = Arrays.copyOf(tints, nt);
         }

         int h = bakeItem(model, m.tintIndices, tints);
         if (h < 0) {
            return h;
         } else {
            if (m.count == m.handles.length) {
               m.handles = Arrays.copyOf(m.handles, m.count * 2);
               m.tints = Arrays.copyOf(m.tints, m.count * 2);
            }

            m.handles[m.count] = h;
            m.tints[m.count] = tints;
            m.count++;
            changes++;
            return h;
         }
      }
   }

   private static int[] tintIndices(C_41102159 model) {
      int[] found = new int[4];
      int n = 0;

      for (int f = 0; f <= FACINGS.length; f++) {
         List<C_85259637> quads = f < FACINGS.length ? model.m_14859469(FACINGS[f]) : model.m_89748930();

         for (int i = 0; i < quads.size(); i++) {
            C_85259637 q = quads.get(i);
            if (q.m_19123181()) {
               int t = q.m_86353134();
               boolean known = false;

               for (int k = 0; k < n; k++) {
                  known |= found[k] == t;
               }

               if (!known) {
                  if (n == found.length) {
                     found = Arrays.copyOf(found, n * 2);
                  }

                  found[n++] = t;
               }
            }
         }
      }

      return n == 0 ? null : Arrays.copyOf(found, n);
   }

   private static int bakeItem(C_41102159 model, int[] tintIndices, int[] tints) {
      int quads = 0;

      for (int f = 0; f <= FACINGS.length; f++) {
         List<C_85259637> qs = f < FACINGS.length ? model.m_14859469(FACINGS[f]) : model.m_89748930();

         for (int i = 0; i < qs.size(); i++) {
            if (qs.get(i).m_02641246().length < 28) {
               return -1;
            }
         }

         quads += qs.size();
      }

      if (quads == 0) {
         return 0;
      } else if (quads > 16384) {
         return -1;
      } else {
         ByteBuffer out = reserve(quads);

         for (int f = 0; f <= FACINGS.length; f++) {
            List<C_85259637> qs = f < FACINGS.length ? model.m_14859469(FACINGS[f]) : model.m_89748930();

            for (int ix = 0; ix < qs.size(); ix++) {
               C_85259637 q = qs.get(ix);
               int color = -1;
               if (q.m_19123181() && tintIndices != null) {
                  for (int k = 0; k < tintIndices.length; k++) {
                     if (tintIndices[k] == q.m_86353134()) {
                        color = tints[k];
                     }
                  }
               }

               C_93816630 d = q.m_22904726().m_50026159();
               int normal = normal(d.m_32364273(), d.m_62825721(), d.m_23514936());
               int[] vd = q.m_02641246();
               int stride = vd.length / 4;

               for (int v = 0; v < 4; v++) {
                  int o = v * stride;
                  vertex(
                     out,
                     Float.intBitsToFloat(vd[o]),
                     Float.intBitsToFloat(vd[o + 1]),
                     Float.intBitsToFloat(vd[o + 2]),
                     Float.intBitsToFloat(vd[o + 4]),
                     Float.intBitsToFloat(vd[o + 5]),
                     normal,
                     argbToRgba(color)
                  );
               }
            }
         }

         return create(out, quads);
      }
   }

   private static ByteBuffer reserve(int quads) {
      int bytes = quads * 4 * 32;
      if (buf.capacity() < bytes) {
         buf = ByteBuffer.allocateDirect(Integer.highestOneBit(bytes) << 1).order(ByteOrder.nativeOrder());
      }

      buf.clear();
      return buf;
   }

   private static void vertex(ByteBuffer out, float x, float y, float z, float u, float v, int normal, int rgba) {
      vertex(out, x, y, z, u, v, normal, rgba, 0);
   }

   private static void vertex(ByteBuffer out, float x, float y, float z, float u, float v, int normal, int rgba, int requires) {
      out.putFloat(x).putFloat(y).putFloat(z).putFloat(u).putFloat(v).putInt(normal).putInt(rgba).putInt(requires);
   }

   private static int create(ByteBuffer out, int quads) {
      ArcEntity a = arc;
      if (a == null) {
         return -1;
      } else {
         out.flip();
         int h = a.createModel(out, quads * 4);
         if (h > 0) {
            HANDLES.add(h);
            creates++;
         }

         return h;
      }
   }

   private static int normal(float x, float y, float z) {
      return snorm8(x) | snorm8(y) << 8 | snorm8(z) << 16;
   }

   private static int snorm8(float f) {
      int i = Math.round(Math.max(-1.0F, Math.min(1.0F, f)) * 127.0F);
      return i & 0xFF;
   }

   private static int argbToRgba(int argb) {
      return argb & -16711936 | argb >>> 16 & 0xFF | (argb & 0xFF) << 16;
   }

   private static final class ItemMeshes {
      int[] tintIndices;
      int[][] tints = new int[2][];
      int[] handles = new int[2];
      int count;
   }
}
