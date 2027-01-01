package dev.aetheris.arc.api;

import java.util.Arrays;

public final class KeptPasses {
   public static final int ALIGN = 3360;
   public int[] words = new int[1024];
   public int wordCount;
   public byte[] vertices = new byte[8192];
   public int vertexBytes;
   public int vertexBase;
   public int[] offsets = new int[64];
   public int offsetCount;
   public int[] meshes = new int[64];
   public int meshCount;
   public int draws;
   public static final int GROUPS = 10;
   public static final int ALL_GROUPS = 1023;
   public static final int FOG = 2;
   public static final int LIGHTS = 4;
   private static final int OP_PASS_BEGIN = 1;
   private static final int OP_PASS_END = 2;
   private static final int OP_HANDBACK = 64;
   private static final int OP_MATRIX = 71;
   private static final int OP_DRAW = 72;
   private static final int OP_LABEL = 79;
   public boolean inline;
   public int arrayDraws;
   public int align = 3360;
   public int[] textures = new int[16];
   public int textureCount;
   private int[] ranges = new int[8];
   private int rangeCount;
   private final int[] leading = new int[10];
   private int asBefore;
   private int unused;
   private int dirtyAtEnd;
   private boolean valid;

   public boolean valid() {
      return this.valid;
   }

   public void invalidate() {
      this.valid = false;
   }

   public void reset(int words, int bytes) {
      this.valid = false;
      if (this.words.length < words) {
         this.words = new int[Integer.highestOneBit(words) << 1];
      }

      if (this.vertices.length < bytes) {
         this.vertices = new byte[Integer.highestOneBit(bytes) << 1];
      }

      this.wordCount = words;
      this.vertexBytes = bytes;
      this.offsetCount = 0;
      this.meshCount = 0;
      this.draws = 0;
      this.inline = false;
      this.align = 3360;
   }

   public static int group(int op, int firstWord) {
      return op >= 65 && op <= 70 ? 1 << op - 65 : (op == 71 ? 1 << 6 + (firstWord & 3) : 0);
   }

   public void plan(int[] before, int[] at, int[] size, int dirtyAtEnd) {
      this.inline = false;
      this.rangeCount = 0;
      this.textureCount = 0;
      this.arrayDraws = 0;
      this.asBefore = 0;
      this.dirtyAtEnd = dirtyAtEnd;
      int[] w = this.words;
      int seen = 0;
      int later = 0;
      int flags = 0;
      int from = -1;
      boolean first = true;

      for (int p = 0; p < this.wordCount; p += w[p] >>> 16) {
         int op = w[p] & 65535;
         int len = w[p] >>> 16;
         if (op != 1) {
            if (op == 64) {
               from = p + len;
            } else if (op == 2) {
               if (seen != 1023 || first) {
                  return;
               }

               this.range(from, p);
            } else {
               if (op == 76 || op == 83 || op == 79) {
                  return;
               }

               int g = group(op, w[p + 1]);
               if (op == 65) {
                  flags |= w[p + 1];
               } else if (op == 69) {
                  this.texture(w[p + 1]);
                  this.texture(w[p + 2]);
               }

               if (g == 0) {
                  first = false;
                  if (op == 72) {
                     this.arrayDraws++;
                  }
               } else if (first) {
                  if ((seen & g) != 0) {
                     return;
                  }

                  int i = Integer.numberOfTrailingZeros(g);
                  this.leading[i] = p;
                  int skip = g >= 64 ? 2 : 1;
                  if (Arrays.equals(w, p + skip, p + len, before, at[i], at[i] + size[i])) {
                     this.asBefore |= g;
                  }

                  seen |= g;
                  from = p + len;
               } else {
                  later |= g;
               }
            }
         }
      }

      this.unused = (((flags & 32) == 0 ? 2 : 0) | ((flags & 64) == 0 ? 4 : 0)) & ~later;
      this.inline = this.rangeCount > 0;
   }

   private void range(int from, int to) {
      if (this.rangeCount == this.ranges.length) {
         this.ranges = Arrays.copyOf(this.ranges, this.rangeCount * 2);
      }

      this.ranges[this.rangeCount++] = from;
      this.ranges[this.rangeCount++] = to;
   }

   private void texture(int name) {
      if (name != 0) {
         for (int i = 0; i < this.textureCount; i++) {
            if (this.textures[i] == name) {
               return;
            }
         }

         if (this.textureCount == this.textures.length) {
            this.textures = Arrays.copyOf(this.textures, this.textureCount * 2);
         }

         this.textures[this.textureCount++] = name;
      }
   }

   public int needed(int dirty, int same) {
      return dirty == 1023 ? 1023 : 1023 & ~this.unused & (dirty | ~(same & this.asBefore));
   }

   public int dirtyAfter(int dirty, int same) {
      int written = this.needed(dirty, same);
      return 1023 & (this.dirtyAtEnd | written & ~same | ~written & (dirty | ~this.asBefore));
   }

   public void copyInto(KeptPasses.Sink out, int dirty, int same) {
      int need = this.needed(dirty, same);

      for (int i = 0; i < 10; i++) {
         if ((need & 1 << i) != 0) {
            out.copy(this.words, this.leading[i], this.words[this.leading[i]] >>> 16);
         }
      }

      for (int ix = 0; ix < this.rangeCount; ix += 2) {
         out.copy(this.words, this.ranges[ix], this.ranges[ix + 1] - this.ranges[ix]);
      }
   }

   public void validate() {
      this.valid = true;
   }

   public void offsetAt(int at) {
      if (this.offsetCount == this.offsets.length) {
         this.offsets = Arrays.copyOf(this.offsets, this.offsetCount * 2);
      }

      this.offsets[this.offsetCount++] = at;
   }

   public void mesh(int handle) {
      if (this.meshCount == this.meshes.length) {
         this.meshes = Arrays.copyOf(this.meshes, this.meshCount * 2);
      }

      this.meshes[this.meshCount++] = handle;
   }

   public boolean usesMesh(int handle) {
      for (int i = 0; i < this.meshCount; i++) {
         if (this.meshes[i] == handle) {
            return true;
         }
      }

      return false;
   }

   public int placeAt(int used) {
      return used + Math.floorMod(this.vertexBase - used, this.align);
   }

   public void moveTo(int base) {
      int delta = base - this.vertexBase;
      if (delta != 0) {
         for (int i = 0; i < this.offsetCount; i++) {
            this.words[this.offsets[i]] = this.words[this.offsets[i]] + delta;
         }

         this.vertexBase = base;
      }
   }

   public interface Sink {
      void copy(int[] var1, int var2, int var3);
   }
}
