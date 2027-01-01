package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.arc.CaptureFast;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_68333747;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class SectionCost {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.sectionCost");
   private static final boolean STORY = Boolean.getBoolean("aetheris.diag.bridgeStory");
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final int WINDOW = 400;
   private static final String[] KINDS = new String[]{"new section, sky light of the chunk", "new section below others", "section already there"};
   private static final List<List<long[]>> DONE = new ArrayList<>();
   private static final String[] WHERE = new String[]{"the game's own", "bridge above the scene", "bridge over the void"};
   private static int where;
   private static long[] now;
   private static long[] last;
   private static boolean fresh;
   private static long start;
   private static long skyStart;
   private static int skyInSearches;
   private static long skyInSearchesNs;
   private static int ticks;
   private static final int ROW = 64;
   private static final int EVERY = 4;
   private static final Random RANDOM;
   private static C_32594356 first;
   private static int step;
   private static final List<C_14917579> CHUNKS;
   private static final List<Integer> MISSING;
   private static final List<C_56057114[]> ASIDE;
   private static final List<int[]> HEIGHTS;
   private static boolean overVoid;

   private SectionCost() {
   }

   public static void placeStart(C_64041439 w, C_32594356 pos, C_15815210 state) {
      now = null;
      if (state.m_41958956() != C_53524147.f_11276734 && pos.m_62825721() >= 0 && pos.m_62825721() <= 255 && Thread.currentThread() == CaptureFast.clientThread
         )
       {
         fresh = w.m_41814513(pos).m_38475086()[pos.m_62825721() >> 4] == null;
         now = new long[6];
         start = System.nanoTime();
      }
   }

   public static void placeEnd(C_64041439 w, C_32594356 pos, boolean changed) {
      long[] n = now;
      if (n != null) {
         n[0] = System.nanoTime() - start;
         now = null;
         if (changed) {
            int kind = !fresh ? 2 : (n[1] > 0L ? 0 : 1);
            DONE.get(where * KINDS.length + kind).add(n);
            last = n;
            if (kind == 0) {
               LOGGER.info(
                  String.format(
                     Locale.ROOT,
                     "[section] %s, first block at %d %d %d: %.3f ms, %.3f ms of it the chunk's sky light; %d positions told, %d sections with blocks and %d without newly marked",
                     WHERE[where],
                     pos.m_32364273(),
                     pos.m_62825721(),
                     pos.m_23514936(),
                     n[0] / 1000000.0,
                     n[1] / 1000000.0,
                     n[2],
                     n[3],
                     n[4]
                  )
               );
            }
         }
      }
   }

   public static void skyStart() {
      skyStart = System.nanoTime();
   }

   public static void skyEnd() {
      long ns = System.nanoTime() - skyStart;
      if (now != null) {
         now[1] = now[1] + ns;
      } else {
         skyInSearches++;
         skyInSearchesNs += ns;
      }
   }

   public static void told() {
      if (now != null) {
         now[2]++;
      }
   }

   public static void mark(C_68333747 r, boolean needed) {
      if (Thread.currentThread() == CaptureFast.clientThread && r.m_34795040() != needed) {
         if (needed) {
            if (now != null) {
               now[hasBlocks(r) ? 3 : 4]++;
            }
         } else if (last != null && hasBlocks(r)) {
            last[5]++;
         }
      }
   }

   private static boolean hasBlocks(C_68333747 r) {
      C_64041439 w = Minecraft.m_20213497().f_26407825;
      C_32594356 p = r.m_08421318();
      if (w != null && p != null && p.m_62825721() >= 0 && p.m_62825721() <= 255) {
         C_56057114 e = w.m_41814513(p).m_38475086()[p.m_62825721() >> 4];
         return e != null && !e.m_34742482();
      } else {
         return false;
      }
   }

   public static void tick(C_64041439 w) {
      if (++ticks % 400 == 0) {
         report();
      }

      if (STORY && ticks >= 200 && ticks % 4 == 0 && Minecraft.m_20213497().f_28396371 != null) {
         if (step != 0 || choose(w)) {
            if (step < 64) {
               where = overVoid ? 2 : 1;

               try {
                  w.m_38188749(first.m_78204897(step, 0, 0), C_53524147.f_06064716.m_52891069(), 3);
               } finally {
                  where = 0;
               }

               step++;
            } else {
               for (int i = 0; i < 64; i++) {
                  w.m_38188749(first.m_78204897(i, 0, 0), C_53524147.f_11276734.m_52891069(), 3);
               }

               for (int c = 0; c < CHUNKS.size(); c++) {
                  C_56057114[] s = CHUNKS.get(c).m_38475086();

                  for (int y = 0; y < 16; y++) {
                     if ((MISSING.get(c) >> y & 1) != 0 && s[y] != null && s[y].m_34742482()) {
                        s[y] = null;
                     }
                  }
               }

               for (int c = 0; c < ASIDE.size(); c++) {
                  System.arraycopy(ASIDE.get(c), 0, CHUNKS.get(c).m_38475086(), 0, 16);
                  System.arraycopy(HEIGHTS.get(c), 0, CHUNKS.get(c).m_26512460(), 0, 256);
               }

               if (!ASIDE.isEmpty()) {
                  w.m_76770021(first.m_32364273() - 32, 0, first.m_23514936() - 32, first.m_32364273() + 64 + 32, 255, first.m_23514936() + 32);
               }

               ASIDE.clear();
               HEIGHTS.clear();
               overVoid = !overVoid;
               step = 0;
               last = null;
            }
         }
      }
   }

   private static boolean choose(C_64041439 w) {
      C_32594356 p = new C_32594356(Minecraft.m_20213497().f_28396371);
      int x = p.m_32364273() - 32;
      int z = overVoid ? ((p.m_23514936() >> 4) + 4 << 4) + 8 : p.m_23514936() + 3;
      CHUNKS.clear();
      MISSING.clear();
      int there = 0;

      for (int cx = (x >> 4) - 1; cx <= (x + 64 >> 4) + 1; cx++) {
         for (int cz = (z >> 4) - 1; cz <= (z >> 4) + 1; cz++) {
            C_14917579 c = w.m_27928573(cx, cz);
            if (c.getClass() != C_14917579.class) {
               return false;
            }

            int missing = 0;

            for (int y = 0; y < 16; y++) {
               missing |= c.m_38475086()[y] == null ? 1 << y : 0;
            }

            CHUNKS.add(c);
            MISSING.add(overVoid ? '\uffff' : missing);
            there |= ~missing & 65535;
         }
      }

      if (!overVoid) {
         int s = Math.max(p.m_62825721() >> 4, 32 - Integer.numberOfLeadingZeros(there));
         if (s > 15) {
            LOGGER.info("[section] no height without sections here: {}", Integer.toBinaryString(there));
            return false;
         } else {
            first = new C_32594356(x, (s << 4) + RANDOM.nextInt(16), z);
            return true;
         }
      } else {
         for (C_14917579 c : CHUNKS) {
            ASIDE.add((C_56057114[])c.m_38475086().clone());
            HEIGHTS.add((int[])c.m_26512460().clone());
            Arrays.fill(c.m_38475086(), null);
            Arrays.fill(c.m_26512460(), 0);
         }

         first = new C_32594356(x, 64 + RANDOM.nextInt(16), z);
         return true;
      }
   }

   private static void report() {
      for (int k = 0; k < DONE.size(); k++) {
         List<long[]> d = DONE.get(k);
         if (!d.isEmpty()) {
            LOGGER.info(
               String.format(
                  Locale.ROOT,
                  "[section] %s, %s: %d placements so far, median %.3f ms (longest %.3f), sky light %.3f ms; mean told %.0f, newly marked %.1f with blocks and %.1f without, built until the next one %.1f",
                  WHERE[k / KINDS.length],
                  KINDS[k % KINDS.length],
                  d.size(),
                  median(d, 0),
                  d.stream().mapToLong(n -> n[0]).max().orElse(0L) / 1000000.0,
                  median(d, 1),
                  mean(d, 2),
                  mean(d, 3),
                  mean(d, 4),
                  mean(d, 5)
               )
            );
         }
      }

      LOGGER.info(
         String.format(
            Locale.ROOT, "[section] sky light of a chunk recalculated by light searches: %d times, %.2f ms", skyInSearches, skyInSearchesNs / 1000000.0
         )
      );
   }

   private static double median(List<long[]> d, int i) {
      long[] v = d.stream().mapToLong(n -> n[i]).toArray();
      Arrays.sort(v);
      return v[v.length / 2] / 1000000.0;
   }

   private static double mean(List<long[]> d, int i) {
      return d.stream().mapToLong(n -> n[i]).average().orElse(0.0);
   }

   static {
      for (int i = 0; i < WHERE.length * KINDS.length; i++) {
         DONE.add(new ArrayList<>());
      }

      RANDOM = new Random(12L);
      CHUNKS = new ArrayList<>();
      MISSING = new ArrayList<>();
      ASIDE = new ArrayList<>();
      HEIGHTS = new ArrayList<>();
   }
}
