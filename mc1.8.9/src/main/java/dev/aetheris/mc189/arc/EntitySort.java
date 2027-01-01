package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.perf.Opt;
import java.util.Arrays;
import java.util.Locale;

public final class EntitySort {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.entitySortAB");
   static final boolean ON = Opt.enabled("entitysort") && (AB || Boolean.getBoolean("aetheris.opt.entitysort"));
   static boolean bypass;
   private static int row;
   private static int sortedRow;
   private static long groupsRow;
   private static long setsRow;
   private static long largestRow;
   private static long sortNs;
   private static long joinNs;
   private static long frames;
   private static long[] order = new long[256];
   private static int[] scratch = new int[4096];
   private static int[] setKey = new int[64];
   private static int[] setSize = new int[64];
   private static int[] rootOf = new int[64];
   private static int[] roots = new int[64];
   private static InstanceGroups.Group[] moved = new InstanceGroups.Group[64];

   private EntitySort() {
   }

   static boolean live() {
      return ON && CompatRecorder.deferAvailable();
   }

   public static int side() {
      return AB ? ((150 & 1 << row) != 0 ? 1 : 0) : -1;
   }

   static boolean enabled() {
      return live() && !bypass && (!AB || (150 & 1 << row) != 0);
   }

   public static String finish() {
      int p = sortedRow;
      String f = ","
         + (p > 0 ? 1 : 0)
         + ","
         + (p > 0 ? String.format(Locale.ROOT, "%.1f,%.1f,%.1f", (double)groupsRow / p, (double)setsRow / p, (double)largestRow / p) : ",,");
      f = f + String.format(Locale.ROOT, ",%.1f,%.1f", frames > 0L ? sortNs / 1000.0 / frames : 0.0, frames > 0L ? joinNs / 1000.0 / frames : 0.0);
      sortedRow = 0;
      largestRow = 0L;
      setsRow = 0L;
      groupsRow = 0L;
      frames = 0L;
      joinNs = 0L;
      sortNs = 0L;
      row = row + 1 & 7;
      return f;
   }

   static void join(InstanceGroups.Group[] groups, int count) {
      long t0 = AB ? System.nanoTime() : 0L;
      join0(groups, count);
      if (AB) {
         joinNs = joinNs + (System.nanoTime() - t0);
      }
   }

   private static void join0(InstanceGroups.Group[] groups, int count) {
      int first = -1;

      for (int i = 0; i < count; i++) {
         InstanceGroups.Group g = groups[i];
         if (opaque(g)) {
            if (first < 0) {
               first = find(g.slot);
            } else {
               int r = find(g.slot);
               if (r != first) {
                  int[] link = InstanceGroups.link;
                  if (r < first) {
                     link[first] = r;
                     first = r;
                  } else {
                     link[r] = first;
                  }
               }
            }
         }
      }
   }

   private static int find(int slot) {
      int[] link = InstanceGroups.link;
      int r = slot;

      while (link[r] != r) {
         r = link[r];
      }

      while (link[slot] != r) {
         int next = link[slot];
         link[slot] = r;
         slot = next;
      }

      return r;
   }

   private static boolean opaque(InstanceGroups.Group g) {
      return (g.flags & 9) == 0;
   }

   static void sort(InstanceGroups.Group[] used, int size) {
      if (AB) {
         frames++;
      }

      if (enabled()) {
         long t0 = AB ? System.nanoTime() : 0L;
         sort0(used, size);
         if (AB) {
            sortNs = sortNs + (System.nanoTime() - t0);
         }
      }
   }

   private static void sort0(InstanceGroups.Group[] used, int size) {
      sortedRow++;
      if (setKey.length < size) {
         setKey = new int[Integer.highestOneBit(size) << 1];
         setSize = new int[setKey.length];
         EntitySort.rootOf = new int[setKey.length];
         EntitySort.roots = new int[setKey.length];
         moved = new InstanceGroups.Group[setKey.length];
      }

      int[] key = setKey;
      Arrays.fill(key, 0, size, Integer.MAX_VALUE);
      int[] sizes = setSize;
      Arrays.fill(sizes, 0, size, 0);
      int[] rootOf = EntitySort.rootOf;
      int[] roots = EntitySort.roots;
      int n = 0;
      int sets = 0;
      int largest = 0;

      for (int i = 0; i < size; i++) {
         InstanceGroups.Group g = used[i];
         if (opaque(g) && g.count != 0) {
            if (g.slot != i) {
               return;
            }

            int nearest = g.count > 1 ? sortRecords(g) : distanceBits(g.data, 0);
            int r = find(i);
            rootOf[i] = r;
            if (nearest < key[r]) {
               key[r] = nearest;
            }

            if (sizes[r]++ == 0) {
               roots[sets++] = r;
            }

            if (sizes[r] > largest) {
               largest = sizes[r];
            }

            n++;
         }
      }

      groupsRow += n;
      setsRow += sets;
      largestRow += largest;
      if (sets >= 2) {
         long[] o = order(sets);

         for (int s = 0; s < sets; s++) {
            int rx = roots[s];
            o[s] = (long)key[rx] << 32 | rx;
         }

         Arrays.sort(o, 0, sets);
         int at = 0;

         for (int s = 0; s < sets; s++) {
            int rx = (int)o[s];
            key[rx] = at;
            at += sizes[rx];
         }

         InstanceGroups.Group[] m = moved;

         for (int ix = 0; ix < size; ix++) {
            InstanceGroups.Group g = used[ix];
            if (opaque(g) && g.count != 0) {
               m[key[rootOf[ix]]++] = g;
            }
         }

         int k = 0;

         for (int ixx = 0; ixx < size; ixx++) {
            InstanceGroups.Group g = used[ixx];
            if (opaque(g) && g.count != 0) {
               used[ixx] = m[k++];
            }
         }

         Arrays.fill(m, 0, n, null);
      }
   }

   private static int sortRecords(InstanceGroups.Group g) {
      int w = 16;
      int c = g.count;
      int[] d = g.data;
      long[] o = order(c);
      boolean sorted = true;
      int last = 0;

      for (int k = 0; k < c; k++) {
         int key = distanceBits(d, k * 16);
         sorted &= key >= last;
         last = key;
         o[k] = (long)key << 32 | k;
      }

      if (sorted) {
         return (int)(o[0] >>> 32);
      } else {
         Arrays.sort(o, 0, c);
         if (scratch.length < c * 16) {
            scratch = new int[Integer.highestOneBit(c * 16) << 1];
         }

         int[] s = scratch;

         for (int k = 0; k < c; k++) {
            System.arraycopy(d, (int)o[k] * 16, s, k * 16, 16);
         }

         System.arraycopy(s, 0, d, 0, c * 16);
         return (int)(o[0] >>> 32);
      }
   }

   private static long[] order(int n) {
      if (order.length < n) {
         order = new long[Integer.highestOneBit(n) << 1];
      }

      return order;
   }

   private static int distanceBits(int[] d, int at) {
      float x = Float.intBitsToFloat(d[at + 3]);
      float y = Float.intBitsToFloat(d[at + 7]);
      float z = Float.intBitsToFloat(d[at + 11]);
      return Float.floatToRawIntBits(x * x + y * y + z * z) & 2147483647;
   }
}
