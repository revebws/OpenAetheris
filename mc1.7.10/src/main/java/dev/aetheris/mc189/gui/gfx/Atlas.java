package dev.aetheris.mc189.gui.gfx;

import java.util.Arrays;
import net.minecraft.unmapped.C_88095733;

class Atlas {
   static final int START = 1024;
   static final int MAX = 4096;
   private int texture = -1;
   private int textureSize;
   private int[] data;
   private int size;
   private final Shelves shelves = new Shelves(1024, 4096);
   private boolean dirty;
   private int generation;

   Atlas() {
      this.size = 1024;
      this.data = this.create(this.size);
      this.empty();
   }

   private void empty() {
      Arrays.fill(this.data, 0);

      for (int y = 0; y < 4; y++) {
         for (int x = 0; x < 4; x++) {
            this.data[y * this.size + x] = -1;
         }
      }

      this.dirty = true;
      this.generation++;
   }

   private void grow(int newSize) {
      int[] old = this.data;
      this.data = this.create(newSize);

      for (int y = 0; y < this.size; y++) {
         System.arraycopy(old, y * this.size, this.data, y * newSize, this.size);
      }

      this.size = newSize;
      this.dirty = true;
   }

   int[] create(int size) {
      return new int[size * size];
   }

   int size() {
      return this.size;
   }

   int generation() {
      return this.generation;
   }

   void beginFrame() {
      if (this.shelves.startOver(System.nanoTime())) {
         this.empty();
      }
   }

   int reserve(int w, int h) {
      int at = this.shelves.reserve(w, h);
      if (this.shelves.size() != this.size) {
         this.grow(this.shelves.size());
      }

      return at;
   }

   void putAlpha(int at, int w, int h, byte[] alpha) {
      int x0 = at & 65535;
      int y0 = at >>> 16;

      for (int y = 0; y < h; y++) {
         int row = (y0 + y) * this.size + x0;

         for (int x = 0; x < w; x++) {
            int a = alpha[y * w + x] & 255;
            this.data[row + x] = a << 24 | 16777215;
         }
      }

      this.dirty = true;
   }

   int bind() {
      if (this.textureSize != this.size) {
         this.dispose();
         this.texture = C_88095733.m_92095050();
         C_88095733.m_31360690(this.texture, this.size, this.size);
         this.textureSize = this.size;
      }

      if (this.dirty) {
         C_88095733.m_54769946(this.texture, this.data, this.size, this.size);
         this.dirty = false;
      }

      return this.texture;
   }

   void dispose() {
      if (this.texture != -1) {
         C_88095733.m_63913887(this.texture);
         this.texture = -1;
      }
   }
}
