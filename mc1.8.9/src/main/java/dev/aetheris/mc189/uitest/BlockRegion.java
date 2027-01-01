package dev.aetheris.mc189.uitest;

import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;

final class BlockRegion {
   private final int cx0;
   private final int cz0;
   private final int size;
   private final char[][][] chunks;

   private BlockRegion(int cx0, int cz0, int size) {
      this.cx0 = cx0;
      this.cz0 = cz0;
      this.size = size;
      this.chunks = new char[size * size][][];
   }

   static BlockRegion capture(C_64041439 world, int cx, int cz, int radius) {
      BlockRegion r = new BlockRegion(cx - radius, cz - radius, 2 * radius + 1);

      for (int i = 0; i < r.size; i++) {
         for (int j = 0; j < r.size; j++) {
            r.chunks[i * r.size + j] = sections(world, r.cx0 + i, r.cz0 + j);
         }
      }

      return r;
   }

   private static char[][] sections(C_64041439 world, int cx, int cz) {
      C_14917579 c = world.m_27928573(cx, cz);
      if (c != null && !c.m_44951106()) {
         C_56057114[] storage = c.m_38475086();
         char[][] out = new char[16][];

         for (int s = 0; s < 16; s++) {
            if (storage[s] != null) {
               out[s] = (char[])storage[s].m_62107772().clone();
            }
         }

         return out;
      } else {
         return null;
      }
   }

   int loadedChunks() {
      int n = 0;

      for (char[][] c : this.chunks) {
         if (c != null) {
            n++;
         }
      }

      return n;
   }

   int solidBlocks() {
      int n = 0;

      for (char[][] c : this.chunks) {
         if (c != null) {
            for (char[] s : c) {
               if (s != null) {
                  for (char v : s) {
                     if (v != 0) {
                        n++;
                     }
                  }
               }
            }
         }
      }

      return n;
   }

   C_15815210 get(int x, int y, int z) {
      int i = (x >> 4) - this.cx0;
      int j = (z >> 4) - this.cz0;
      if (i >= 0 && j >= 0 && i < this.size && j < this.size && y >= 0 && y <= 255 && this.chunks[i * this.size + j] != null) {
         char[] s = this.chunks[i * this.size + j][y >> 4];
         return C_81592558.f_04547090.m_06589052(s == null ? 0 : s[(y & 15) << 8 | (z & 15) << 4 | x & 15]);
      } else {
         return null;
      }
   }

   int diff(C_64041439 world, StringBuilder detail) {
      int differ = 0;
      int listed = 0;

      for (int i = 0; i < this.size; i++) {
         for (int j = 0; j < this.size; j++) {
            char[][] want = this.chunks[i * this.size + j];
            if (want != null) {
               int cx = this.cx0 + i;
               int cz = this.cz0 + j;
               char[][] have = sections(world, cx, cz);
               if (have == null) {
                  differ++;
                  if (listed++ < 4) {
                     detail.append(" chunk ").append(cx).append(',').append(cz).append(" missing;");
                  }
               } else {
                  for (int s = 0; s < 16; s++) {
                     char[] a = want[s];
                     char[] b = have[s];
                     if (a != null || b != null) {
                        for (int k = 0; k < 4096; k++) {
                           char va = a == null ? 0 : a[k];
                           char vb = b == null ? 0 : b[k];
                           if (va != vb) {
                              differ++;
                              if (listed++ < 4) {
                                 int x = cx * 16 + (k & 15);
                                 int z = cz * 16 + (k >> 4 & 15);
                                 int y = s * 16 + (k >> 8);
                                 detail.append(' ')
                                    .append(x)
                                    .append(',')
                                    .append(y)
                                    .append(',')
                                    .append(z)
                                    .append(" live ")
                                    .append(C_81592558.f_04547090.m_06589052(va))
                                    .append(" replay ")
                                    .append(C_81592558.f_04547090.m_06589052(vb))
                                    .append(';');
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }

      return differ;
   }
}
