package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;
import java.nio.ByteBuffer;
import java.util.Arrays;

public final class RingDirect {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.ringDirectAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.ringDirectCheck");
   public static final boolean ON = CaptureFast.ON
      && Opt.enabled("ringdirect")
      && (Boolean.getBoolean("aetheris.opt.ringdirect") || AB || CHECK || "ringdirect".equals(System.getProperty("aetheris.abshot.opt")));
   public static final boolean COUNT = AB || CHECK;
   private static final boolean SHRINK = Boolean.getBoolean("aetheris.diag.ringDirectShrink");
   private static final boolean NO_TAIL = Boolean.getBoolean("aetheris.diag.ringDirectNoTail");
   private static boolean rowOn = !AB;
   private static boolean pairOn = true;
   private static int row;
   private static boolean loop;
   private static ByteBuffer buf;
   private static ArcEntity entity;
   private static InstanceGroups.Group[] prev = new InstanceGroups.Group[64];
   private static int prevCount;
   private static InstanceGroups.Group[] ringed = new InstanceGroups.Group[64];
   private static int ringedCount;
   private static long loops;
   private static long ranged;
   private static long inPlace;
   private static long copied;
   private static long fallbacksSeen;
   private static long checked;
   private static long mismatches;
   private static int logged;
   private static final int[] REC = new int[16];

   private RingDirect() {
   }

   static boolean begin(ArcEntity e, int reserve, boolean packet) {
      loop = true;
      if (packet && rowOn && pairOn && prevCount != 0 && !EntitySort.live()) {
         int n = prevCount;
         InstanceGroups.Group[] p = prev;
         int records = 0;

         for (int i = 0; i < n; i++) {
            records += cap(p[i].last);
         }

         int tail = NO_TAIL ? 0 : (SHRINK ? 2 * records + 64 : Math.max(32, records >> 3));
         int block = records + tail;
         if (block > 0 && e.instanceRoom() >= 2 * block + reserve) {
            int at = e.reserveInstances(records, tail);
            if (at < 0) {
               return false;
            } else {
               ByteBuffer b = e.instanceSlot();
               if (b == null) {
                  return true;
               } else {
                  buf = b;
                  entity = e;
                  if (ringed.length < n) {
                     ringed = new InstanceGroups.Group[Math.max(n, ringed.length * 2)];
                  }

                  int pos = at;
                  int m = 0;

                  for (int i = 0; i < n; i++) {
                     InstanceGroups.Group g = p[i];
                     int cap = cap(g.last);
                     if (cap != 0) {
                        g.ringAt = pos;
                        g.ringCap = cap;
                        g.arrayBase = CHECK ? 0 : cap;
                        pos += cap * 16 * 4;
                        ringed[m++] = g;
                     }
                  }

                  ringedCount = m;
                  if (COUNT) {
                     loops++;
                     ranged += records;
                  }

                  return true;
               }
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   private static int cap(int last) {
      if (last <= 0) {
         return 0;
      } else {
         return SHRINK ? last >> 1 : last + Math.max(2, last >> 3);
      }
   }

   static boolean open() {
      return ringedCount > 0;
   }

   static void loopEnd(InstanceGroups.Group[] used, int n) {
      if (loop) {
         loop = false;
         if (COUNT && ringedCount > 0) {
            for (int i = 0; i < n; i++) {
               InstanceGroups.Group g = used[i];
               int r = Math.min(g.count, g.ringCap);
               inPlace += r;
               copied = copied + (g.count - r);
            }

            if (CHECK) {
               check();
            }
         } else if (COUNT) {
            for (int i = 0; i < n; i++) {
               copied = copied + used[i].count;
            }
         }

         clearRanges();
         if (prev.length < n) {
            prev = new InstanceGroups.Group[Math.max(n, prev.length * 2)];
         }

         InstanceGroups.Group[] p = prev;

         for (int i = 0; i < n; i++) {
            InstanceGroups.Group g = used[i];
            g.last = g.count;
            p[i] = g;
         }

         for (int i = n; i < prevCount; i++) {
            p[i] = null;
         }

         prevCount = n;
      }
   }

   static void abandon() {
      loop = false;
      clearRanges();
      forget();
   }

   static void forget() {
      clearRanges();
      Arrays.fill(prev, 0, prevCount, null);
      prevCount = 0;
   }

   private static void clearRanges() {
      InstanceGroups.Group[] r = ringed;

      for (int i = 0; i < ringedCount; i++) {
         r[i].ringCap = 0;
         r[i].arrayBase = 0;
         r[i].ringAt = 0;
         r[i] = null;
      }

      ringedCount = 0;
      buf = null;
   }

   private static void check() {
      int[] rec = REC;

      for (int i = 0; i < ringedCount; i++) {
         InstanceGroups.Group g = ringed[i];
         int r = Math.min(g.count, g.ringCap);

         for (int k = 0; k < r; k++) {
            get(g, k, rec, 0);
            checked++;
            int o = k * 16;

            for (int w = 0; w < 16; w++) {
               if (rec[w] != g.data[o + w]) {
                  mismatches++;
                  if (logged < 8) {
                     logged++;
                     AetherisClient.LOGGER
                        .warn("[ringdirect] check: record {} of group (model {}, texture {}, flags {}) differs at word {}", k, g.model, g.texture, g.flags, w);
                  }
                  break;
               }
            }
         }
      }
   }

   static void put(
      InstanceGroups.Group g,
      int k,
      int w0,
      int w1,
      int w2,
      int w3,
      int w4,
      int w5,
      int w6,
      int w7,
      int w8,
      int w9,
      int w10,
      int w11,
      int w12,
      int w13,
      int w14,
      int w15
   ) {
      ByteBuffer b = buf;
      int at = g.ringAt + k * 64;
      b.putLong(at, w0 & 4294967295L | (long)w1 << 32);
      b.putLong(at + 8, w2 & 4294967295L | (long)w3 << 32);
      b.putLong(at + 16, w4 & 4294967295L | (long)w5 << 32);
      b.putLong(at + 24, w6 & 4294967295L | (long)w7 << 32);
      b.putLong(at + 32, w8 & 4294967295L | (long)w9 << 32);
      b.putLong(at + 40, w10 & 4294967295L | (long)w11 << 32);
      b.putLong(at + 48, w12 & 4294967295L | (long)w13 << 32);
      b.putLong(at + 56, w14 & 4294967295L | (long)w15 << 32);
      if (CHECK) {
         int[] s = g.reserve();
         int o = k * 16;
         s[o] = w0;
         s[o + 1] = w1;
         s[o + 2] = w2;
         s[o + 3] = w3;
         s[o + 4] = w4;
         s[o + 5] = w5;
         s[o + 6] = w6;
         s[o + 7] = w7;
         s[o + 8] = w8;
         s[o + 9] = w9;
         s[o + 10] = w10;
         s[o + 11] = w11;
         s[o + 12] = w12;
         s[o + 13] = w13;
         s[o + 14] = w14;
         s[o + 15] = w15;
      }
   }

   static void get(InstanceGroups.Group g, int k, int[] dst, int at) {
      ByteBuffer b = buf;
      int from = g.ringAt + k * 64;

      for (int i = 0; i < 16; i += 2) {
         long v = b.getLong(from + i * 4);
         dst[at + i] = (int)v;
         dst[at + i + 1] = (int)(v >>> 32);
      }
   }

   public static void pair(boolean on) {
      pairOn = on;
   }

   public static String finishRow() {
      long f = entity != null ? entity.blockFallbacks() : 0L;
      String s = ","
         + (rowOn && pairOn ? 1 : 0)
         + ","
         + loops
         + ","
         + ranged
         + ","
         + inPlace
         + ","
         + copied
         + ","
         + (f - fallbacksSeen)
         + ","
         + checked
         + ","
         + mismatches;
      fallbacksSeen = f;
      loops = 0L;
      ranged = 0L;
      inPlace = 0L;
      copied = 0L;
      checked = 0L;
      mismatches = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 >>> row & 1) != 0;
      }

      return s;
   }

   static {
      if (ON) {
         Opt.markUsed("ringdirect");
      }
   }
}
