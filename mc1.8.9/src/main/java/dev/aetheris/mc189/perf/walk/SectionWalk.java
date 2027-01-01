package dev.aetheris.mc189.perf.walk;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.diag.FrameCost;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.alloc.CutAlloc;
import dev.aetheris.mc189.perf.mixin.sectionskip.RenderInfoWalkAccessor;
import dev.aetheris.mc189.perf.mixin.sectionskip.ViewFrustumWalkAccessor;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_61390454;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_68333747;

public final class SectionWalk {
   private static Object lastInfos;
   private static int stamp;
   private static volatile boolean compiledChanged = true;
   private static final boolean KEEP = PerfConfig.bool("aetheris.sectionwalk.keep", true);
   private static final boolean CHECK = Boolean.getBoolean("aetheris.diag.sectionWalkCheck");
   private static int added;
   private static int keptN = -1;
   private static int keptStamp;
   private static int keptAdded;
   private static int keptLoaded;
   private static C_64041439 keptWorld;
   private static C_68333747[] keptChunks;
   private static long checks;
   private static long missing;
   private static long extra;
   private static int[] entityIdx = new int[64];
   private static int[] teIdx = new int[256];
   private static int teCount;
   private static final SectionWalk.IndexIterator ENTITY_SECTIONS = new SectionWalk.IndexIterator();
   private static final SectionWalk.IndexIterator TE_SECTIONS = new SectionWalk.IndexIterator();
   public static final boolean ON = Opt.enabled("sectionskip");
   private static long[] marks = new long[64];

   private SectionWalk() {
   }

   private static void worldLeft() {
      lastInfos = null;
      keptN = -1;
      keptWorld = null;
      keptChunks = null;
   }

   public static void markCompiledChanged() {
      compiledChanged = true;
   }

   public static void entityAdded() {
      added++;
   }

   public static int visit(List<?> infos) {
      restamp(infos);
      return stamp;
   }

   public static Iterator<Object> entitySections(List<?> infos, C_64041439 world, C_61390454 frustum) {
      long t0 = FrameCost.begin();
      entitySectionsNow(infos, world, frustum);
      Iterator<Object> it = ENTITY_SECTIONS.inView();
      FrameCost.end(FrameCost.Item.ENTITY_SECTIONS, FrameCost.Item.ENTITY_LOOP, t0);
      return it;
   }

   public static Iterator<Object> allEntitySections(List<?> infos, C_64041439 world, C_61390454 frustum) {
      return entitySectionsNow(infos, world, frustum);
   }

   private static Iterator<Object> entitySectionsNow(List<?> infos, C_64041439 world, C_61390454 frustum) {
      restamp(infos);
      List<C_42232651> loaded = world.f_97717459;
      if (keptN >= 0
         && FrameCost.use(FrameCost.Item.ENTITY_LOOP, KEEP)
         && keptStamp == stamp
         && keptAdded == added
         && keptLoaded == loaded.size()
         && keptWorld == world
         && keptChunks == frustum.f_18242127) {
         if (CHECK) {
            check(infos, world, frustum);
         }

         ENTITY_SECTIONS.reset(infos, entityIdx, keptN);
         return ENTITY_SECTIONS;
      } else {
         int n = findEntitySections(infos, world, frustum);
         keptN = n;
         keptStamp = stamp;
         keptAdded = added;
         keptLoaded = loaded.size();
         keptWorld = world;
         keptChunks = frustum.f_18242127;
         ENTITY_SECTIONS.reset(infos, entityIdx, n);
         return ENTITY_SECTIONS;
      }
   }

   private static void check(List<?> infos, C_64041439 world, C_61390454 frustum) {
      int[] kept = Arrays.copyOf(entityIdx, keptN);
      int n = findEntitySections(infos, world, frustum);
      int miss = 0;

      for (int i = 0; i < n; i++) {
         if (Arrays.binarySearch(kept, entityIdx[i]) < 0) {
            miss++;
         }
      }

      checks++;
      extra = extra + (keptN - (n - miss));
      missing += miss;
      if (miss > 0 && missing == miss) {
         AetherisClient.LOGGER.warn("[sectionwalk] check: {} of {} sections with entities are not kept", miss, n);
      }

      if (checks == 1L || checks == 1000L || checks % 50000L == 0L) {
         AetherisClient.LOGGER.info("[sectionwalk] check: {} frames, {} sections missing, {} kept without an entity", checks, missing, extra);
      }

      System.arraycopy(kept, 0, entityIdx, 0, keptN);
   }

   private static int findEntitySections(List<?> infos, C_64041439 world, C_61390454 frustum) {
      List<C_42232651> loaded = world.f_97717459;
      ViewFrustumWalkAccessor f = (ViewFrustumWalkAccessor)frustum;
      C_68333747[] chunks = frustum.f_18242127;
      int cx = f.aetheris$countX();
      int cy = f.aetheris$countY();
      int cz = f.aetheris$countZ();
      int[] idx = entityIdx;
      int n = 0;
      if (chunks != null && cx > 0 && cz > 0) {
         int i = 0;

         for (int size = loaded.size(); i < size; i++) {
            C_42232651 e = loaded.get(i);
            if (e.f_68256007) {
               int sy = e.f_41825647;
               if (sy >= 0 && sy < cy) {
                  int sx = e.f_04365121;
                  int sz = e.f_49167582;
                  int ix = sx % cx;
                  if (ix < 0) {
                     ix += cx;
                  }

                  int iz = sz % cz;
                  if (iz < 0) {
                     iz += cz;
                  }

                  C_68333747 rc = chunks[(iz * cy + sy) * cx + ix];
                  if (rc != null) {
                     WalkStamp ws = (WalkStamp)rc;
                     if (ws.aetheris$walkStamp() == stamp) {
                        C_32594356 p = rc.m_08421318();
                        if (p.m_32364273() >> 4 == sx && p.m_62825721() >> 4 == sy && p.m_23514936() >> 4 == sz) {
                           if (n == idx.length) {
                              idx = Arrays.copyOf(idx, n * 2);
                              entityIdx = idx;
                           }

                           idx[n++] = ws.aetheris$walkIndex();
                        }
                     }
                  }
               }
            }
         }
      }

      return sortUnique(idx, n, infos.size());
   }

   public static Iterator<Object> tileEntitySections(List<?> infos) {
      restamp(infos);
      if (compiledChanged) {
         compiledChanged = false;
         int[] idx = teIdx;
         int n = 0;
         int i = 0;

         for (int size = infos.size(); i < size; i++) {
            C_68333747 rc = ((RenderInfoWalkAccessor)infos.get(i)).aetheris$walkChunk();
            if (!rc.m_06437328().m_84877672().isEmpty()) {
               if (n == idx.length) {
                  idx = Arrays.copyOf(idx, n * 2);
                  teIdx = idx;
               }

               idx[n++] = i;
            }
         }

         teCount = n;
      }

      TE_SECTIONS.reset(infos, teIdx, teCount);
      return TE_SECTIONS.inView();
   }

   private static void restamp(List<?> infos) {
      if (infos != lastInfos) {
         lastInfos = infos;
         stamp++;
         int s = stamp;
         int i = 0;

         for (int size = infos.size(); i < size; i++) {
            ((WalkStamp)((RenderInfoWalkAccessor)infos.get(i)).aetheris$walkChunk()).aetheris$setWalk(s, i);
         }

         compiledChanged = true;
      }
   }

   private static int sortUnique(int[] a, int n, int bound) {
      if (n < 2) {
         return n;
      } else if (CutAlloc.SORT_UNIQUE && !CutAlloc.abOld()) {
         int[] expected = CutAlloc.CHECK ? Arrays.copyOf(a, n) : null;
         int w = marked(a, n, bound);
         if (w < 0) {
            return sortUniqueArrays(a, n);
         } else {
            if (expected != null) {
               int v = sortUniqueArrays(expected, n);
               CutAlloc.check(CutAlloc.Item.SORT_UNIQUE, Arrays.equals(expected, 0, v, a, 0, w), v + " / " + w + " indices");
            }

            return w;
         }
      } else {
         return sortUniqueArrays(a, n);
      }
   }

   private static int marked(int[] a, int n, int bound) {
      for (int i = 0; i < n; i++) {
         if (a[i] < 0 || a[i] >= bound) {
            return -1;
         }
      }

      int words = bound + 63 >>> 6;
      if (marks.length < words) {
         marks = new long[Math.max(words, marks.length * 2)];
      }

      long[] m = marks;

      for (int ix = 0; ix < n; ix++) {
         int v = a[ix];
         m[v >>> 6] = m[v >>> 6] | 1L << v;
      }

      int w = 0;

      for (int k = 0; k < words; k++) {
         long x = m[k];
         if (x != 0L) {
            m[k] = 0L;

            while (true) {
               a[w++] = k << 6 | Long.numberOfTrailingZeros(x);
               x &= x - 1L;
               if (x == 0L) {
                  break;
               }
            }
         }
      }

      return w;
   }

   private static int sortUniqueArrays(int[] a, int n) {
      Arrays.sort(a, 0, n);
      int w = 1;

      for (int i = 1; i < n; i++) {
         if (a[i] != a[w - 1]) {
            a[w++] = a[i];
         }
      }

      return w;
   }

   static {
      WorldEnd.onLeave(SectionWalk::worldLeft);
   }

   private static final class IndexIterator implements Iterator<Object> {
      private List<?> list;
      private int[] idx;
      private int n;
      private int pos;
      private int[] seen = new int[64];

      Iterator<Object> inView() {
         if (WideWalk.holds(this.list)) {
            if (this.seen.length < this.n) {
               this.seen = new int[Math.max(this.n, 2 * this.seen.length)];
            }

            int m = 0;

            for (int i = 0; i < this.n; i++) {
               if (WideWalk.inView(((RenderInfoWalkAccessor)this.list.get(this.idx[i])).aetheris$walkChunk())) {
                  this.seen[m++] = this.idx[i];
               }
            }

            this.idx = this.seen;
            this.n = m;
         }

         return this;
      }

      void reset(List<?> list, int[] idx, int n) {
         this.list = list;
         this.idx = idx;
         this.n = n;
         this.pos = 0;
      }

      @Override
      public boolean hasNext() {
         return this.pos < this.n;
      }

      @Override
      public Object next() {
         if (this.pos >= this.n) {
            throw new NoSuchElementException();
         } else {
            return this.list.get(this.idx[this.pos++]);
         }
      }
   }
}
