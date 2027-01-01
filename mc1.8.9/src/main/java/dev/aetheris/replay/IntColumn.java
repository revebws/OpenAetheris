package dev.aetheris.replay;

import java.util.Arrays;

public final class IntColumn {
   private static final int BITS = 10;
   private static final int SIZE = 1024;
   private static final int MASK = 1023;
   private Object[] blocks = new Object[16];
   private int[] base = new int[16];
   private int[] open = new int[1024];
   private int count;
   private long bytes;

   public long bytes() {
      return this.bytes + (this.blocks.length + 1024) * 8L;
   }

   public void add(int v) {
      this.open[this.count & 1023] = v;
      if ((++this.count & 1023) == 0) {
         this.pack((this.count >>> 10) - 1);
      }
   }

   public int size() {
      return this.count;
   }

   public int get(int i) {
      int b = i >>> 10;
      if (b == this.count >>> 10) {
         return this.open[i & 1023];
      } else {
         Object o = this.blocks[b];
         if (o == null) {
            return this.base[b];
         } else if (o instanceof byte[]) {
            return this.base[b] + (((byte[])o)[i & 1023] & 0xFF);
         } else {
            return o instanceof char[] ? this.base[b] + ((char[])o)[i & 1023] : ((int[])o)[i & 1023];
         }
      }
   }

   private void pack(int b) {
      if (b == this.blocks.length) {
         this.blocks = Arrays.copyOf(this.blocks, b * 2);
         this.base = Arrays.copyOf(this.base, b * 2);
      }

      int min = this.open[0];
      int max = min;

      for (int v : this.open) {
         min = Math.min(min, v);
         max = Math.max(max, v);
      }

      this.base[b] = min;
      long range = (long)max - min;
      if (range != 0L) {
         if (range < 256L) {
            byte[] n = new byte[1024];

            for (int i = 0; i < 1024; i++) {
               n[i] = (byte)(this.open[i] - min);
            }

            this.blocks[b] = n;
            this.bytes += 1024L;
         } else if (range < 65536L) {
            char[] n = new char[1024];

            for (int i = 0; i < 1024; i++) {
               n[i] = (char)(this.open[i] - min);
            }

            this.blocks[b] = n;
            this.bytes += 2048L;
         } else {
            this.blocks[b] = this.open;
            this.bytes += 4096L;
            this.open = new int[1024];
         }
      }
   }
}
