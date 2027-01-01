package dev.aetheris.mc189.world;

import java.util.ArrayList;

public final class IntPools {
   public static final boolean SHARED = Boolean.getBoolean("aetheris.intcache.shared");
   private static final int SMALL = 256;
   private static final ThreadLocal<IntPools> POOLS = ThreadLocal.withInitial(IntPools::new);
   private int largeSize = 256;
   private final ArrayList<int[]> freeSmall = new ArrayList<>();
   private final ArrayList<int[]> usedSmall = new ArrayList<>();
   private final ArrayList<int[]> freeLarge = new ArrayList<>();
   private final ArrayList<int[]> usedLarge = new ArrayList<>();

   private IntPools() {
   }

   public static IntPools get() {
      return POOLS.get();
   }

   public int[] take(int size) {
      if (size <= 256) {
         int[] a = this.freeSmall.isEmpty() ? new int[256] : this.freeSmall.remove(this.freeSmall.size() - 1);
         this.usedSmall.add(a);
         return a;
      } else {
         int[] a;
         if (size > this.largeSize) {
            this.largeSize = size;
            this.freeLarge.clear();
            this.usedLarge.clear();
            a = new int[this.largeSize];
         } else {
            a = this.freeLarge.isEmpty() ? new int[this.largeSize] : this.freeLarge.remove(this.freeLarge.size() - 1);
         }

         this.usedLarge.add(a);
         return a;
      }
   }

   public void reset() {
      if (!this.freeLarge.isEmpty()) {
         this.freeLarge.remove(this.freeLarge.size() - 1);
      }

      if (!this.freeSmall.isEmpty()) {
         this.freeSmall.remove(this.freeSmall.size() - 1);
      }

      this.freeLarge.addAll(this.usedLarge);
      this.freeSmall.addAll(this.usedSmall);
      this.usedLarge.clear();
      this.usedSmall.clear();
   }

   public String sizes() {
      return "cache: "
         + this.freeLarge.size()
         + ", tcache: "
         + this.freeSmall.size()
         + ", allocated: "
         + this.usedLarge.size()
         + ", tallocated: "
         + this.usedSmall.size()
         + " (this thread)";
   }
}
