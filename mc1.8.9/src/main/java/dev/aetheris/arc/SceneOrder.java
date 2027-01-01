package dev.aetheris.arc;

import java.util.Arrays;

public final class SceneOrder {
   private static final int NUMBER_BITS = 10;
   public static final int MOST = 1024;
   private final int[] list = new int[1024];
   private int named;
   private boolean waiting = true;
   private int[] keys = new int[64];

   public void forget() {
      this.named = 0;
      this.waiting = true;
   }

   public void renumber() {
      if (this.named != 0) {
         this.forget();
      }
   }

   public void look(int[] at, int sections) {
      if (!this.holds(at, sections)) {
         this.sort(at, sections);
         this.waiting = true;
      }
   }

   private boolean holds(int[] at, int sections) {
      int last = -1;

      for (int i = 0; i < sections; i++) {
         int now = at[i < this.named ? this.list[i] : i];
         if (now >= 0) {
            if (now < last) {
               return false;
            }

            last = now;
         }
      }

      return true;
   }

   private void sort(int[] at, int sections) {
      if (this.keys.length < sections) {
         this.keys = new int[Math.max(sections, this.keys.length * 2)];
      }

      int n = 0;

      for (int i = 0; i < sections; i++) {
         if (at[i] >= 0) {
            this.keys[n++] = at[i] << 10 | i;
         }
      }

      Arrays.sort(this.keys, 0, n);
      this.named = 0;

      for (int ix = 0; ix < n; ix++) {
         this.list[this.named++] = this.keys[ix] & 1023;
      }

      for (int ix = 0; ix < sections; ix++) {
         if (at[ix] < 0) {
            this.list[this.named++] = ix;
         }
      }
   }

   public int count() {
      return !this.waiting ? 0 : Math.max(1, this.named);
   }

   public int[] list() {
      if (this.named == 0) {
         this.list[0] = 0;
      }

      return this.list;
   }

   public void sent() {
      this.waiting = false;
   }

   public int place(int section) {
      for (int i = 0; i < this.named; i++) {
         if (this.list[i] == section) {
            return i;
         }
      }

      return section;
   }
}
