package dev.aetheris.mc189.perf.frame;

import java.util.Arrays;

public final class PcmPieces {
   private static final int SHIFT = 15;
   private static final int BLOCK = 32768;
   private byte[][] blocks = new byte[8][];
   private int size;

   public void add(byte[] piece, int bytes) {
      int left = piece == null ? 0 : Math.min(bytes, piece.length);
      int from = 0;

      while (left > 0) {
         int block = this.size >> 15;
         int at = this.size & 32767;
         if (block == this.blocks.length) {
            this.blocks = Arrays.copyOf(this.blocks, block * 2);
         }

         if (this.blocks[block] == null) {
            this.blocks[block] = new byte[32768];
         }

         int n = Math.min(left, 32768 - at);
         System.arraycopy(piece, from, this.blocks[block], at, n);
         this.size += n;
         from += n;
         left -= n;
      }
   }

   public int size() {
      return this.size;
   }

   public void cut(int bytes) {
      this.size = Math.min(this.size, bytes);
   }

   public byte[] join() {
      byte[] out = new byte[this.size];

      for (int at = 0; at < this.size; at += 32768) {
         System.arraycopy(this.blocks[at >> 15], 0, out, at, Math.min(32768, this.size - at));
      }

      return out;
   }
}
