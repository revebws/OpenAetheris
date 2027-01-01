package dev.aetheris.mc189.perf.chunk;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.mixin.chunkfill.ObjectIntIdentityMapAccessor;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;

public final class ChunkFill {
   private static final String DIAG = System.getProperty("aetheris.diag.chunkfill", "");
   private static final boolean REF = Boolean.getBoolean("aetheris.diag.chunkfill.ref");
   private static final boolean CHECK = Boolean.getBoolean("aetheris.diag.chunkfillCheck");
   private static final boolean TIMING = !DIAG.isEmpty();
   private static final int NON_AIR = 1;
   private static final int TICKS = 2;
   private static final int OPAQUE = 4;
   private static volatile byte[] table;
   private static volatile int tableStates = -1;
   private static final Object LOCK = new Object();
   private static PrintWriter out;
   private static long second = -1L;
   private static long sections;
   private static long sectionNanos;
   private static long maps;
   private static long mapNanos;
   private static long checked;
   private static long different;
   private static long loggedSecond = -1L;
   private static long loggedDifferent;

   private ChunkFill() {
   }

   private static byte[] table() {
      List<?> states = ((ObjectIntIdentityMapAccessor)C_81592558.f_04547090).aetheris$objects();
      int n = states.size();
      byte[] t = table;
      if (t != null && tableStates == n) {
         return t;
      } else {
         t = new byte[65536];
         C_81592558 air = C_53524147.f_11276734;

         for (int id = 0; id < t.length; id++) {
            C_15815210 state = C_81592558.f_04547090.m_06589052(id);
            C_81592558 block = state == null ? air : state.m_41958956();
            int f = 0;
            if (block != air) {
               f |= 1;
               if (block.m_20353541()) {
                  f |= 2;
               }
            }

            if (block.m_76486297() != 0) {
               f |= 4;
            }

            t[id] = (byte)f;
         }

         table = t;
         tableStates = n;
         return t;
      }
   }

   public static long counts(char[] data) {
      long t0 = !TIMING && !CHECK ? 0L : System.nanoTime();
      long r = REF ? countsRef(data) : countsFast(data);
      if (TIMING || CHECK) {
         long dt = System.nanoTime() - t0;
         boolean diff = CHECK && (REF ? countsFast(data) : countsRef(data)) != r;
         note(true, dt, diff);
      }

      return r;
   }

   private static long countsFast(char[] data) {
      byte[] t = table();
      int nonAir = 0;
      int tick = 0;

      for (char c : data) {
         int f = t[c];
         nonAir += f & 1;
         tick += f >> 1 & 1;
      }

      return (long)tick << 32 | nonAir;
   }

   private static long countsRef(char[] data) {
      int nonAir = 0;
      int tick = 0;

      for (char c : data) {
         C_81592558 block = blockOf(c);
         if (block != C_53524147.f_11276734) {
            nonAir++;
            if (block.m_20353541()) {
               tick++;
            }
         }
      }

      return (long)tick << 32 | nonAir;
   }

   private static C_81592558 blockOf(int id) {
      C_15815210 state = C_81592558.f_04547090.m_06589052(id);
      return (state != null ? state : C_53524147.f_11276734.m_52891069()).m_41958956();
   }

   public static int heightMap(C_56057114[] storages, int top, int[] heightMap, int[] precipitation) {
      long t0 = !TIMING && !CHECK ? 0L : System.nanoTime();
      int[] before = CHECK ? (int[])heightMap.clone() : null;
      int r = REF ? heightMapRef(storages, top, heightMap, precipitation) : heightMapFast(storages, top, heightMap, precipitation);
      if (TIMING || CHECK) {
         long dt = System.nanoTime() - t0;
         boolean diff = false;
         if (CHECK) {
            int[] otherPrecipitation = new int[precipitation.length];
            int m = REF ? heightMapFast(storages, top, before, otherPrecipitation) : heightMapRef(storages, top, before, otherPrecipitation);
            diff = m != r || !Arrays.equals(before, heightMap) || !Arrays.equals(otherPrecipitation, precipitation);
         }

         note(false, dt, diff);
      }

      return r;
   }

   private static int heightMapFast(C_56057114[] storages, int top, int[] heightMap, int[] precipitation) {
      byte[] t = table();
      int minimum = Integer.MAX_VALUE;

      for (int x = 0; x < 16; x++) {
         label55:
         for (int z = 0; z < 16; z++) {
            precipitation[x + (z << 4)] = -999;
            int l = top + 16;

            while (l > 0) {
               int y = l - 1;
               int s = y >> 4;
               C_56057114 storage = s < storages.length ? storages[s] : null;
               if (storage == null) {
                  l = s << 4;
               } else {
                  char[] data = storage.m_62107772();
                  int bottom = s << 4;
                  int column = z << 4 | x;
                  boolean found = false;

                  while (true) {
                     if (y >= bottom) {
                        if ((t[data[(y & 15) << 8 | column]] & 4) == 0) {
                           y--;
                           continue;
                        }

                        found = true;
                     }

                     if (found) {
                        l = y + 1;
                        heightMap[column] = l;
                        if (l < minimum) {
                           minimum = l;
                        }
                        continue label55;
                     }

                     l = bottom;
                     break;
                  }
               }
            }
         }
      }

      return minimum;
   }

   private static int heightMapRef(C_56057114[] storages, int top, int[] heightMap, int[] precipitation) {
      int minimum = Integer.MAX_VALUE;

      for (int j = 0; j < 16; j++) {
         for (int k = 0; k < 16; k++) {
            precipitation[j + (k << 4)] = -999;

            for (int l = top + 16; l > 0; l--) {
               int y = l - 1;
               C_81592558 block = C_53524147.f_11276734;
               if (y >> 4 < storages.length) {
                  C_56057114 storage = storages[y >> 4];
                  if (storage != null) {
                     block = storage.m_73544726(j, y & 15, k);
                  }
               }

               if (block.m_76486297() != 0) {
                  heightMap[k << 4 | j] = l;
                  if (l < minimum) {
                     minimum = l;
                  }
                  break;
               }
            }
         }
      }

      return minimum;
   }

   public static String[] selfTest(C_64041439 w, int cx, int cz, int radius) {
      int sectionsSeen = 0;
      int chunksSeen = 0;
      int bad = 0;
      String first = "";
      Random random = new Random(1L);
      int states = ((ObjectIntIdentityMapAccessor)C_81592558.f_04547090).aetheris$objects().size();
      List<char[]> made = new ArrayList<>();
      made.add(new char[4096]);
      char[] mixed = new char[4096];

      for (int i = 0; i < mixed.length; i++) {
         mixed[i] = (char)(random.nextInt(4) == 0 ? random.nextInt(65536) : random.nextInt(Math.max(1, states)));
      }

      made.add(mixed);
      List<C_56057114[]> chunks = new ArrayList<>();
      List<Integer> tops = new ArrayList<>();

      for (int x = cx - radius; x <= cx + radius; x++) {
         for (int z = cz - radius; z <= cz + radius; z++) {
            C_14917579 c = w.m_27928573(x, z);
            if (c != null && !c.m_44951106()) {
               chunks.add(c.m_38475086());
               tops.add(c.m_53229737());

               for (C_56057114 s : c.m_38475086()) {
                  if (s != null) {
                     made.add(s.m_62107772());
                  }
               }
            }
         }
      }

      char stone = (char)C_81592558.f_04547090.m_14336240(C_53524147.f_55862445.m_52891069());
      char glass = (char)C_81592558.f_04547090.m_14336240(C_53524147.f_75048302.m_52891069());
      int[][] layouts = new int[][]{{0}, {15}, {16}, {255}, {0, 255}, new int[0]};

      for (int[] ys : layouts) {
         C_56057114[] arr = new C_56057114[16];
         int top = 0;

         for (int y : ys) {
            int sx = y >> 4;
            if (arr[sx] == null) {
               arr[sx] = new C_56057114(sx << 4, true);
            }

            for (int col = 0; col < 256; col += 3) {
               arr[sx].m_62107772()[(y & 15) << 8 | col] = stone;
               arr[sx].m_62107772()[(y & 15) << 8 | (col + 1) % 256] = glass;
            }

            top = Math.max(top, sx << 4);
         }

         if (ys.length == 0) {
            arr[7] = new C_56057114(112, true);
            top = 112;
         }

         chunks.add(arr);
         tops.add(top);
      }

      byte[] t = table();

      for (char[] d : made) {
         sectionsSeen++;
         long a = countsFast(d);
         long b = countsRef(d);
         if (a != b) {
            bad++;
            if (first.isEmpty()) {
               first = "section " + sectionsSeen + ": table " + a + ", vanilla " + b;
            }
         }
      }

      for (int i = 0; i < chunks.size(); i++) {
         chunksSeen++;
         int[] h1 = new int[256];
         int[] h2 = new int[256];
         int[] p1 = new int[256];
         int[] p2 = new int[256];

         for (int k = 0; k < 256; k++) {
            h1[k] = h2[k] = 1000 + k;
         }

         int m1 = heightMapFast(chunks.get(i), tops.get(i), h1, p1);
         int m2 = heightMapRef(chunks.get(i), tops.get(i), h2, p2);
         if (m1 != m2 || !Arrays.equals(h1, h2) || !Arrays.equals(p1, p2)) {
            bad++;
            if (first.isEmpty()) {
               first = "chunk " + chunksSeen + ": minimum " + m1 + " / " + m2;
            }
         }
      }

      boolean ok = bad == 0 && t != null && sectionsSeen > 2 && chunksSeen > layouts.length;
      return new String[]{
         Boolean.toString(ok), sectionsSeen + " sections and " + chunksSeen + " chunks, " + bad + " different" + (first.isEmpty() ? "" : " (" + first + ")")
      };
   }

   private static void note(boolean section, long nanos, boolean diff) {
      synchronized (LOCK) {
         long now = System.nanoTime() / 1000000000L;
         if (now != second) {
            flush();
            second = now;
         }

         if (section) {
            sections++;
            sectionNanos += nanos;
         } else {
            maps++;
            mapNanos += nanos;
         }

         if (CHECK) {
            checked++;
            if (diff) {
               different++;
            }
         }
      }
   }

   private static void flush() {
      if (second >= 0L && sections + maps != 0L) {
         if (TIMING) {
            if (out == null) {
               try {
                  out = new PrintWriter(new FileWriter(DIAG, false), true);
                  out.println("second,ref,sections,section_ns,maps,map_ns,checked,different");
               } catch (IOException var1) {
                  AetherisClient.LOGGER.warn("[perf] chunkfill: cannot write {}: {}", DIAG, var1.toString());
               }
            }

            if (out != null) {
               out.println(second + "," + (REF ? 1 : 0) + "," + sections + "," + sectionNanos + "," + maps + "," + mapNanos + "," + checked + "," + different);
            }
         } else if (different != loggedDifferent || second - loggedSecond >= 10L) {
            loggedSecond = second;
            loggedDifferent = different;
            AetherisClient.LOGGER.info("[perf] chunkfill check: {} computed twice, {} different", checked, different);
         }

         mapNanos = 0L;
         maps = 0L;
         sectionNanos = 0L;
         sections = 0L;
         if (TIMING) {
            different = 0L;
            checked = 0L;
         }
      }
   }
}
