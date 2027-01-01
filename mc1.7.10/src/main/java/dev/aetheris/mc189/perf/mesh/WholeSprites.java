package dev.aetheris.mc189.perf.mesh;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Predicate;
import net.minecraft.unmapped.C_74688326;

public final class WholeSprites {
   private static final int LEAST_CELL = 8;
   private static final int MOST_CELLS = 4194304;
   private final int across;
   private final int down;
   private final char[] cells;
   final int whole;
   final int all;

   private WholeSprites(int across, int down, char[] cells, int whole, int all) {
      this.across = across;
      this.down = down;
      this.cells = cells;
      this.whole = whole;
      this.all = all;
   }

   int at(float u, float v) {
      int x = (int)(u * this.across);
      int y = (int)(v * this.down);
      return u >= 0.0F && v >= 0.0F && x < this.across && y < this.down ? this.cells[y * this.across + x] : 0;
   }

   static WholeSprites of(Collection<C_74688326> sprites, Predicate<C_74688326> holed) {
      WholeSprites.Place[] places = new WholeSprites.Place[sprites.size()];
      int n = 0;

      for (C_74688326 s : sprites) {
         places[n++] = new WholeSprites.Place(
            s.m_13377709(), s.m_57418196(), s.m_84112139(), s.m_32165798(), s.m_69911196(), s.m_53884276(), s.m_77620165(), s.m_50184343(), !holed.test(s)
         );
      }

      return of(places);
   }

   static WholeSprites of(WholeSprites.Place[] places) {
      int width = 0;
      int height = 0;
      int wide = 0;
      int high = 0;
      int cell = 16384;
      int whole = 0;

      for (WholeSprites.Place p : places) {
         if (p.width > wide) {
            wide = p.width;
            width = size(p.width, p.minU, p.maxU);
         }

         if (p.height > high) {
            high = p.height;
            height = size(p.height, p.minV, p.maxV);
         }

         if (p.whole) {
            whole++;
            cell = Math.min(cell, Math.min(Integer.highestOneBit(p.width), Integer.highestOneBit(p.height)));
         }
      }

      cell = Math.max(cell, 8);
      if (whole != 0
         && whole <= 65535
         && width >= cell
         && height >= cell
         && width % cell == 0
         && height % cell == 0
         && (long)(width / cell) * (height / cell) <= 4194304L) {
         int across = width / cell;
         int down = height / cell;
         char[] cells = new char[across * down];
         WholeSprites.Place[] numbered = new WholeSprites.Place[whole];
         char number = 0;

         for (WholeSprites.Place p : places) {
            if (p.whole
               && (p.x | p.y | p.width | p.height) % cell == 0
               && lies(p.x, p.width, width, p.minU, p.maxU)
               && lies(p.y, p.height, height, p.minV, p.maxV)) {
               numbered[number++] = p;
               fill(cells, across, cell, p, number);
            }
         }

         boolean[] beside = new boolean[number];
         int left = 0;

         for (int i = 0; i < number; i++) {
            beside[i] = besideHole(cells, across, down, cell, numbered[i]);
         }

         for (int i = 0; i < number; i++) {
            if (beside[i]) {
               fill(cells, across, cell, numbered[i], '\u0000');
            } else {
               left++;
            }
         }

         return left == 0 ? null : new WholeSprites(across, down, cells, left, places.length);
      } else {
         return null;
      }
   }

   private static void fill(char[] cells, int across, int cell, WholeSprites.Place p, char number) {
      for (int y = p.y / cell; y < (p.y + p.height) / cell; y++) {
         Arrays.fill(cells, y * across + p.x / cell, y * across + (p.x + p.width) / cell, number);
      }
   }

   private static boolean besideHole(char[] cells, int across, int down, int cell, WholeSprites.Place p) {
      int x0 = p.x / cell - 1;
      int x1 = (p.x + p.width) / cell;
      int y0 = p.y / cell - 1;
      int y1 = (p.y + p.height) / cell;

      for (int y = y0; y <= y1; y++) {
         for (int x = x0; x <= x1; x += y != y0 && y != y1 ? x1 - x0 : 1) {
            if (cells[Math.floorMod(y, down) * across + Math.floorMod(x, across)] == 0) {
               return true;
            }
         }
      }

      return false;
   }

   private static int size(int pixels, float min, float max) {
      return max > min ? Math.round((pixels - 0.02F) / (max - min)) : 0;
   }

   private static boolean lies(int from, int pixels, int size, float min, float max) {
      return from >= 0 && from + pixels <= size && Math.abs(min * size - from) < 0.25F && Math.abs(max * size - (from + pixels)) < 0.25F;
   }

   static boolean whole(C_74688326 s) {
      if (s.getClass() == C_74688326.class && s.m_81249561() != 0 && !s.m_27627210().contains("glass")) {
         for (int f = 0; f < s.m_81249561(); f++) {
            if (!whole(s.m_47634537(f))) {
               return false;
            }
         }

         return true;
      } else {
         return false;
      }
   }

   static boolean whole(int[][] versions) {
      if (versions != null && versions.length != 0) {
         for (int[] pixels : versions) {
            if (pixels == null) {
               return false;
            }

            int all = -16777216;

            for (int at = 0; at < pixels.length; at += 256) {
               int i = at;

               for (int end = Math.min(at + 256, pixels.length); i < end; i++) {
                  all &= pixels[i];
               }

               if (all != -16777216) {
                  return false;
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   record Place(int x, int y, int width, int height, float minU, float maxU, float minV, float maxV, boolean whole) {
   }
}
