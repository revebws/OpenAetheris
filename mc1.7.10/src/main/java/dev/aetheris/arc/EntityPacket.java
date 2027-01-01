package dev.aetheris.arc;

import dev.aetheris.arc.api.ArcEntity;
import dev.aetheris.arc.api.ArcSwitches;
import java.util.Arrays;

final class EntityPacket {
   int[] instances = new int[16384];
   int[] commands = new int[3584];
   ArcEntity.DrawGroup[] order = new ArcEntity.DrawGroup[512];
   int orderCount;
   int count;
   int words;
   boolean packedDirect;
   private boolean inBlock;
   private int blockAt;
   int tailStart;
   private int tailCap;
   int tailUsed;
   private boolean tailFull;
   int[] tailFirst = new int[512];

   void pack(ArcEntity.DrawGroup[] groups, int size) {
      this.pack(groups, size, ArcSwitches.packDirect);
   }

   void pack(ArcEntity.DrawGroup[] groups, int size, boolean direct) {
      this.inBlock = false;
      this.packedDirect = direct;
      this.order(groups, size);
   }

   boolean packInBlock(ArcEntity.DrawGroup[] groups, int size, int at, int ranged, int tail) {
      this.inBlock = true;
      this.packedDirect = true;
      this.blockAt = at;
      this.tailStart = ranged;
      this.tailCap = tail;
      this.tailUsed = 0;
      this.tailFull = false;
      if (this.tailFirst.length < size) {
         this.tailFirst = new int[Integer.highestOneBit(size) << 1];
      }

      this.order(groups, size);
      return !this.tailFull;
   }

   private void order(ArcEntity.DrawGroup[] groups, int size) {
      this.count = this.words = 0;
      this.orderCount = 0;
      if (this.commands.length / 14 < size) {
         this.commands = new int[Integer.highestOneBit(size) * 28];
      }

      if (this.order.length < size) {
         this.order = new ArcEntity.DrawGroup[Integer.highestOneBit(size) << 1];
      }

      int blendStart = size;
      int glintStart = size;

      for (int i = 0; i < size; i++) {
         ArcEntity.DrawGroup g = groups[i];
         if (g.count != 0 || g.base != null && g.base.count != 0) {
            int rank = rank(g.flags);
            if (rank == 0) {
               this.append(g);
            } else if (rank == 1) {
               if (i < blendStart) {
                  blendStart = i;
               }
            } else if (i < glintStart) {
               glintStart = i;
            }
         }
      }

      for (int ix = blendStart; ix < size; ix++) {
         ArcEntity.DrawGroup g = groups[ix];
         if (rank(g.flags) == 1 && (g.count != 0 || g.base != null && g.base.count != 0)) {
            this.append(g);
         }
      }

      for (int ixx = glintStart; ixx < size; ixx++) {
         ArcEntity.DrawGroup g = groups[ixx];
         if (rank(g.flags) == 2 && (g.count != 0 || g.base != null && g.base.count != 0)) {
            this.append(g);
         }
      }
   }

   static int rank(int flags) {
      return (flags & 8) != 0 ? 2 : ((flags & 1) != 0 ? 1 : 0);
   }

   private void append(ArcEntity.DrawGroup g) {
      if (g.base != null) {
         if (!this.inBlock) {
            this.draw(g, g.base.packFirst, g.base.count);
         }
      } else {
         int n = g.count;
         g.packFirst = this.count;
         if (this.inBlock) {
            int ring = Math.min(n, g.ringCap);
            int rest = n - ring;
            if (ring > 0) {
               this.draw(g, g.ringAt - this.blockAt >> 6, ring);
            }

            int t = -1;
            if (rest > 0) {
               if (this.tailUsed + rest > this.tailCap) {
                  this.tailFull = true;
               } else {
                  t = this.tailStart + this.tailUsed;
                  this.tailUsed += rest;
                  this.draw(g, t, rest);
               }
            }

            this.tailFirst[this.orderCount] = t;
            this.order[this.orderCount++] = g;
            this.count += n;
         } else {
            if (this.packedDirect) {
               this.order[this.orderCount++] = g;
            } else {
               int end = (this.count + n) * 16;
               if (end > this.instances.length) {
                  this.instances = Arrays.copyOf(this.instances, Integer.highestOneBit(end) << 1);
               }

               if (n == 1) {
                  System.arraycopy(g.data, 0, this.instances, this.count * 16, 16);
               } else {
                  System.arraycopy(g.data, 0, this.instances, this.count * 16, n * 16);
               }
            }

            int[] a = this.commands;
            int p = this.words;
            a[p] = 458762;
            a[p + 1] = g.model;
            a[p + 2] = g.texture;
            a[p + 3] = this.count;
            a[p + 4] = n;
            a[p + 5] = g.flags;
            a[p + 6] = Float.floatToRawIntBits(0.1F);
            this.words = p + 7;
            this.count += n;
         }
      }
   }

   private void draw(ArcEntity.DrawGroup g, int first, int n) {
      int[] a = this.commands;
      int p = this.words;
      a[p] = 458762;
      a[p + 1] = g.model;
      a[p + 2] = g.texture;
      a[p + 3] = first;
      a[p + 4] = n;
      a[p + 5] = g.flags;
      a[p + 6] = Float.floatToRawIntBits(0.1F);
      this.words = p + 7;
   }

   int[] gather() {
      int at = 0;

      for (int i = 0; i < this.orderCount; i++) {
         ArcEntity.DrawGroup g = this.order[i];
         int ints = g.count * 16;
         if (at + ints > this.instances.length) {
            this.instances = Arrays.copyOf(this.instances, Integer.highestOneBit(at + ints) << 1);
         }

         System.arraycopy(g.data, 0, this.instances, at, ints);
         at += ints;
      }

      return this.instances;
   }

   void clearOrder() {
      Arrays.fill(this.order, 0, this.orderCount, null);
      this.orderCount = 0;
   }
}
