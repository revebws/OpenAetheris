package dev.aetheris.arc;

import java.util.Arrays;

public final class KeptTags {
   public static final int WORDS = 24;
   public static final int PART_WORDS = 4;
   private static final int PARTS_AT = 20;
   private int added;
   private int kept;
   private float[] distance = new float[64];
   private int[] section = new int[64];
   private int[] records = new int[1536];
   private int[] partFrom = new int[65];
   private int[] parts = new int[512];
   private long[] keys = new long[64];
   private int[] places = new int[64];
   private int[] numbers = new int[64];
   private int[] serials = new int[64];
   private int[] met = new int[2];
   private int metCount;
   private int[] data = new int[0];
   private int ints;
   private int[] last = new int[0];
   private int lastInts;

   public void clear() {
      this.added = 0;
      this.kept = 0;
      this.metCount = 0;
   }

   public int add(int inSection, float farAway, int[] record, int[] tagParts, int partInts) {
      int i = this.added;
      if (i == this.distance.length) {
         this.grow(i * 2);
      }

      this.distance[i] = farAway;
      this.section[i] = inSection;
      System.arraycopy(record, 0, this.records, i * 24, 24);
      int from = i == 0 ? 0 : this.partFrom[i];
      if (from + partInts > this.parts.length) {
         this.parts = Arrays.copyOf(this.parts, Math.max(this.parts.length * 2, from + partInts));
      }

      System.arraycopy(tagParts, 0, this.parts, from, partInts);
      this.partFrom[i] = from;
      this.partFrom[i + 1] = from + partInts;
      this.added = i + 1;
      return i;
   }

   private void grow(int size) {
      this.distance = Arrays.copyOf(this.distance, size);
      this.section = Arrays.copyOf(this.section, size);
      this.records = Arrays.copyOf(this.records, size * 24);
      this.partFrom = Arrays.copyOf(this.partFrom, size + 1);
      this.keys = Arrays.copyOf(this.keys, size);
      this.places = Arrays.copyOf(this.places, size);
      this.numbers = Arrays.copyOf(this.numbers, size);
      this.serials = Arrays.copyOf(this.serials, size);
      this.met = Arrays.copyOf(this.met, (size + 31) / 32);
   }

   public boolean same(int number, float farAway, int[] record, int[] tagParts, int partInts) {
      int from = this.partFrom[number];
      int at = number * 24;
      return Float.floatToRawIntBits(this.distance[number]) == Float.floatToRawIntBits(farAway)
         && Arrays.equals(this.records, at, at + 20, record, 0, 20)
         && Arrays.equals(this.records, at + 20 + 1, at + 24, record, 21, 24)
         && Arrays.equals(this.parts, from, this.partFrom[number + 1], tagParts, 0, partInts);
   }

   public float distance(int number) {
      return this.distance[number];
   }

   public int word(int number, int i) {
      return this.records[number * 24 + i];
   }

   public boolean finish() {
      for (int i = 0; i < this.added; i++) {
         this.keys[i] = (long)Float.floatToIntBits(this.distance[i]) << 32 | i;
      }

      Arrays.sort(this.keys, 0, this.added);
      this.kept = 0;
      int to = this.added;

      while (to > 0) {
         int from = this.group(to);
         boolean lasts = this.oneSection(from, to);

         for (int k = to - 1; k >= from; k--) {
            int number = (int)this.keys[k];
            this.places[number] = lasts ? this.kept : -1;
            if (lasts) {
               this.numbers[this.kept++] = number;
            }
         }

         to = from;
      }

      this.begin();
      this.layout();
      return this.ints > 0 && !Arrays.equals(this.data, 0, this.ints, this.last, 0, this.lastInts);
   }

   private int group(int to) {
      int from = to - 1;

      while (from > 0 && this.keys[from - 1] >>> 32 == this.keys[to - 1] >>> 32) {
         from--;
      }

      return from;
   }

   private boolean oneSection(int from, int to) {
      for (int k = from + 1; k < to; k++) {
         if (this.section[(int)this.keys[k]] != this.section[(int)this.keys[from]]) {
            return false;
         }
      }

      return true;
   }

   private void layout() {
      int partInts = 0;

      for (int p = 0; p < this.kept; p++) {
         partInts += this.partFrom[this.numbers[p] + 1] - this.partFrom[this.numbers[p]];
      }

      this.ints = this.kept * 24 + partInts;
      if (this.data.length < this.ints) {
         this.data = new int[Math.max(this.ints, this.data.length * 2)];
      }

      int at = this.kept * 24;

      for (int p = 0; p < this.kept; p++) {
         int number = this.numbers[p];
         int n = this.partFrom[number + 1] - this.partFrom[number];
         System.arraycopy(this.records, number * 24, this.data, p * 24, 24);
         this.data[p * 24 + 20] = at / 4;
         System.arraycopy(this.parts, this.partFrom[number], this.data, at, n);
         at += n;
      }
   }

   public int[] data() {
      return this.data;
   }

   public int ints() {
      return this.ints;
   }

   public void sent() {
      if (this.last.length < this.ints) {
         this.last = new int[this.data.length];
      }

      System.arraycopy(this.data, 0, this.last, 0, this.ints);
      this.lastInts = this.ints;
   }

   public void forget() {
      this.lastInts = 0;
   }

   public int size() {
      return this.kept;
   }

   public int place(int number) {
      return this.places[number];
   }

   public int number(int place) {
      return this.numbers[place];
   }

   public void begin() {
      Arrays.fill(this.met, 0, (this.kept + 31) / 32, 0);
      this.metCount = 0;
   }

   public void meet(int place, int serial) {
      this.met[place >> 5] = this.met[place >> 5] | 1 << place;
      this.serials[place] = serial;
      this.metCount++;
   }

   public boolean met(int place) {
      return (this.met[place >> 5] >>> place & 1) != 0;
   }

   public int serial(int place) {
      return this.serials[place];
   }

   public int metCount() {
      return this.metCount;
   }

   public int before(int from, float farAway, int serial) {
      int p = from;

      while (p < this.kept && this.first(p, farAway, serial)) {
         p++;
      }

      return p;
   }

   private boolean first(int place, float farAway, int serial) {
      float d = this.distance[this.numbers[place]];
      return d > farAway || d == farAway && (!this.met(place) || this.serials[place] > serial);
   }

   public int lastMet(int from, int to) {
      for (int p = to - 1; p >= from; p--) {
         if (this.met(p)) {
            return p;
         }
      }

      return -1;
   }

   public int bits(int from, int to, int[] out, int at) {
      int n = to - from;

      for (int i = 0; i < n; i += 32) {
         int word = this.met[from + i >> 5] >>> from;
         if ((from & 31) != 0 && (from + i >> 5) + 1 < (this.kept + 31) / 32) {
            word |= this.met[(from + i >> 5) + 1] << -from;
         }

         int left = n - i;
         out[at++] = left < 32 ? word & (1 << left) - 1 : word;
      }

      return at;
   }

   public static float side(double lastTick, double now, float partial, double viewer) {
      return (float)(lastTick + (now - lastTick) * partial - viewer) + 0.0F;
   }

   public static float up(double lastTick, double now, float partial, double viewer, double raise, float height) {
      return (float)(lastTick + (now - lastTick) * partial - viewer + raise) + height + 0.5F;
   }

   public static double get(int low, int high) {
      return Double.longBitsToDouble((long)high << 32 | low & 4294967295L);
   }

   public static void put(int[] out, int at, double value) {
      long bits = Double.doubleToRawLongBits(value);
      out[at] = (int)bits;
      out[at + 1] = (int)(bits >>> 32);
   }
}
