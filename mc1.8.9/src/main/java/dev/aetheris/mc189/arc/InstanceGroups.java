package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.mc189.WorldEnd;
import java.util.Arrays;

final class InstanceGroups {
   private static long[] keys = new long[256];
   private static InstanceGroups.Group[] groups = new InstanceGroups.Group[256];
   private static int size;
   static int frame;
   static int at;
   static int epoch;
   static InstanceGroups.Group[] used = new InstanceGroups.Group[64];
   static int usedCount;
   static int[] link = new int[64];
   static final int MAX_GROUPS = 16384;
   static boolean packet;
   private static final InstanceGroups.Group[] recent = new InstanceGroups.Group[4096];

   static void read(InstanceGroups.Group g, int k, int[] dst, int at) {
      if (k < g.ringCap) {
         RingDirect.get(g, k, dst, at);
      } else {
         System.arraycopy(g.data, (k - g.arrayBase) * 16, dst, at, 16);
      }
   }

   private InstanceGroups() {
   }

   static InstanceGroups.Group lookup(int model, int texture, int flags) {
      if (!packet) {
         return group(model, texture, flags);
      } else {
         int slot = model * 157 + texture + flags * 719 & recent.length - 1;
         InstanceGroups.Group g = recent[slot];
         if (g != null && g.model == model && g.texture == texture && g.flags == flags) {
            if (PacketMode.TRACE) {
               PacketMode.hits++;
            }

            if (PacketMode.CHECK) {
               PacketMode.checks++;
               if (group(model, texture, flags) != g) {
                  PacketMode.errors++;
               }
            }

            return g;
         } else {
            if (PacketMode.TRACE) {
               PacketMode.misses++;
            }

            return recent[slot] = group(model, texture, flags);
         }
      }
   }

   static InstanceGroups.Group group(int model, int texture, int flags) {
      long key = (long)model << 32 | (long)(texture & 67108863) << 6 | flags & 63;
      long[] k = keys;
      int mask = k.length - 1;
      int i = (int)(key ^ key >>> 29 ^ key >>> 41) * -1640531527 >>> 8 & mask;

      while (true) {
         InstanceGroups.Group g = groups[i];
         if (g == null) {
            g = new InstanceGroups.Group(key, model, texture, flags & 63);
            k[i] = key;
            groups[i] = g;
            if (++size * 2 > k.length) {
               grow();
            }

            return g;
         }

         if (k[i] == key) {
            return g;
         }

         i = i + 1 & mask;
      }
   }

   private static void grow() {
      InstanceGroups.Group[] old = groups;
      keys = new long[old.length * 2];
      groups = new InstanceGroups.Group[old.length * 2];
      size = 0;
      int mask = keys.length - 1;

      for (InstanceGroups.Group g : old) {
         if (g != null) {
            long key = g.key;
            int i = (int)(key ^ key >>> 29 ^ key >>> 41) * -1640531527 >>> 8 & mask;

            while (groups[i] != null) {
               i = i + 1 & mask;
            }

            keys[i] = key;
            groups[i] = g;
            size++;
         }
      }
   }

   static int count() {
      return size;
   }

   static void beginFrame() {
      if (size > 16384) {
         clear();
      } else {
         empty();
      }
   }

   private static void empty() {
      EntityCapture.resetGlint();

      for (int i = 0; i < usedCount; i++) {
         used[i].count = 0;
         used[i].shadowCount = 0;
         used[i].placed = 0;
         used[i] = null;
      }

      usedCount = 0;
      at = 0;
      frame++;
   }

   static void clear() {
      RingDirect.forget();
      TileKeep.changed();
      empty();
      epoch++;
      keys = new long[256];
      groups = new InstanceGroups.Group[256];
      Arrays.fill(recent, null);
      size = 0;
   }

   static {
      WorldEnd.onLeave(InstanceGroups::clear);
   }

   static final class Group extends ArcEntity.DrawGroup {
      final long key;
      int frame = -1;
      int slot;
      int last;
      int[] shadow;
      int shadowCount;

      Group(long key, int model, int texture, int flags) {
         super(model, texture, flags);
         this.key = key;
      }

      void add(int[] src, int offset) {
         System.arraycopy(src, offset, this.reserve(), (this.count - this.arrayBase) * 16, 16);
         this.count++;
      }

      int[] reserve() {
         int[] d = this.data;
         if ((this.count + 1 - this.arrayBase) * 16 > d.length) {
            d = Arrays.copyOf(d, Math.max(d.length * 2, (this.count + 1 - this.arrayBase) * 16));
            this.data = d;
         }

         this.join();
         if (this.mark != InstanceGroups.at) {
            this.moveTo(InstanceGroups.at);
         }

         return d;
      }

      void join() {
         if (this.frame != InstanceGroups.frame) {
            this.frame = InstanceGroups.frame;
            if (InstanceGroups.usedCount == InstanceGroups.used.length) {
               InstanceGroups.used = Arrays.copyOf(InstanceGroups.used, InstanceGroups.usedCount * 2);
               InstanceGroups.link = Arrays.copyOf(InstanceGroups.link, InstanceGroups.usedCount * 2);
            }

            this.slot = InstanceGroups.usedCount;
            InstanceGroups.link[InstanceGroups.usedCount] = InstanceGroups.usedCount;
            InstanceGroups.used[InstanceGroups.usedCount++] = this;
         }
      }
   }
}
