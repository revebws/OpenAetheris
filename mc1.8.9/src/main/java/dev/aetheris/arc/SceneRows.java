package dev.aetheris.arc;

import java.util.Arrays;

public final class SceneRows {
   private static final int FLAG_BITS = 6;
   private static final int TEXTURE_BITS = 26;
   private long[] keys = new long[512];
   private int[] at = new int[512];
   private long[] rowKey = new long[256];
   private int[] rowCount = new int[256];
   private int[] rowNext = new int[256];
   private int rows;

   public void clear() {
      Arrays.fill(this.at, 0);
      this.rows = 0;
   }

   public int size() {
      return this.rows;
   }

   public int model(int row) {
      return (int)(this.rowKey[row] >>> 32);
   }

   public int texture(int row) {
      return (int)(this.rowKey[row] >>> 6) & 67108863;
   }

   public int flags(int row) {
      return (int)this.rowKey[row] & 63;
   }

   public int instances(int row) {
      return this.rowCount[row];
   }

   public void count(int model, int texture, int flags) {
      int row = this.row(model, texture, flags);
      this.rowCount[row]++;
   }

   public void start(int row, int first) {
      this.rowNext[row] = first;
   }

   public int place(int model, int texture, int flags) {
      int row = this.row(model, texture, flags);
      return this.rowNext[row]++;
   }

   private int row(int model, int texture, int flags) {
      long key = (long)model << 32 | (long)(texture & 67108863) << 6 | flags & 63;
      int mask = this.keys.length - 1;

      int h;
      for (h = hash(key, mask); this.at[h] != 0; h = h + 1 & mask) {
         if (this.keys[h] == key) {
            return this.at[h] - 1;
         }
      }

      return this.newRow(key, h);
   }

   private int newRow(long key, int h) {
      if (this.rows == this.rowKey.length) {
         this.grow();
         h = this.free(key);
      }

      this.keys[h] = key;
      this.at[h] = this.rows + 1;
      this.rowKey[this.rows] = key;
      this.rowCount[this.rows] = 0;
      return this.rows++;
   }

   private void grow() {
      this.rowKey = Arrays.copyOf(this.rowKey, this.rows * 2);
      this.rowCount = Arrays.copyOf(this.rowCount, this.rows * 2);
      this.rowNext = Arrays.copyOf(this.rowNext, this.rows * 2);
      this.keys = new long[this.rows * 4];
      this.at = new int[this.rows * 4];

      for (int i = 0; i < this.rows; i++) {
         int h = this.free(this.rowKey[i]);
         this.keys[h] = this.rowKey[i];
         this.at[h] = i + 1;
      }
   }

   private int free(long key) {
      int mask = this.keys.length - 1;
      int h = hash(key, mask);

      while (this.at[h] != 0) {
         h = h + 1 & mask;
      }

      return h;
   }

   private static int hash(long key, int mask) {
      return (int)(key ^ key >>> 29 ^ key >>> 41) * -1640531527 >>> 8 & mask;
   }
}
