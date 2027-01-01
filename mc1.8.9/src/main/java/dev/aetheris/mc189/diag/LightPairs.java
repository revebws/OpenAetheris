package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.perf.light.LightMemo;
import dev.aetheris.mc189.perf.light.LightSearches;
import dev.aetheris.mc189.perf.mixin.diagpairs.ChunkLightPairsAccessor;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;
import java.util.TreeSet;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_15815210;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_50078015;
import net.minecraft.unmapped.C_53524147;
import net.minecraft.unmapped.C_56057114;
import net.minecraft.unmapped.C_64041439;
import net.minecraft.unmapped.C_81592558;
import net.minecraft.unmapped.C_92766678;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class LightPairs {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.lightPairs");
   private static final boolean STORIES = Boolean.getBoolean("aetheris.diag.lightStories");
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final int WINDOW = 400;
   private static final int SIDE = 5;
   private static boolean inside;
   private static final List<C_32594356> HEARD = new ArrayList<>();
   private static final byte[] FLUSH = ON ? new byte[50331648] : null;
   private static int flushed;
   private static String label = "game";
   private static final Map<String, List<long[]>> TIMES = new TreeMap<>();
   private static long compared;
   private static long searched;
   private static long different;
   private static int ticks;
   private static int coldTick = -1;
   private static final int ROW = 64;
   private static final int FEW = 16;
   private static C_32594356 ground;
   private static int step;
   private static final Random RANDOM = new Random(24L);

   private LightPairs() {
   }

   public static boolean heard(C_32594356 pos) {
      if (inside) {
         HEARD.add(new C_32594356(pos));
      }

      return inside;
   }

   public static Boolean run(C_64041439 w, C_92766678 type, C_32594356 at, List<C_50078015> listeners) {
      if (!inside && LightSearches.ready(w)) {
         C_32594356 pos = new C_32594356(at);
         boolean each = LightSearches.eachWrite(listeners);
         boolean work = LightSearches.search().hasWork(w, type, pos);
         LightPairs.State before = work ? new LightPairs.State(w, pos) : null;
         LightPairs.State[] after = new LightPairs.State[2];
         boolean cold = !work && ticks % 10 == 0 && coldTick != ticks && RANDOM.nextInt(4) == 0;
         if (cold) {
            coldTick = ticks;
         }

         boolean oursFirst = RANDOM.nextBoolean();
         long[] ns = new long[2];
         int[] answers = new int[2];
         List<List<C_32594356>> told = new ArrayList<>(List.of(List.of(), List.of()));

         for (int i = 0; i < 2; i++) {
            int which = oursFirst ? 1 - i : i;
            if (work && i == 1) {
               before.restore();
            }

            if (work || cold) {
               flush();
            }

            HEARD.clear();
            inside = true;
            long t0 = System.nanoTime();

            try {
               answers[which] = which == 0 ? (w.m_35797881(type, pos) ? 1 : 0) : LightSearches.search().check(w, type, pos, each);
            } finally {
               ns[which] = System.nanoTime() - t0;
               inside = false;
            }

            told.set(which, new ArrayList<>(HEARD));
            after[which] = work ? new LightPairs.State(w, pos) : null;
         }

         List<C_32594356> vanilla = told.get(0);
         List<C_32594356> ours = told.get(1);
         if (answers[1] != -1) {
            compared++;
            searched += work ? 1L : 0L;
            boolean light = !work || after[0].same(after[1]);
            boolean same = answers[0] == answers[1] && light && (each ? vanilla.equals(ours) : sections(vanilla).equals(sections(ours)));
            if (!same && different++ < 5L) {
               LOGGER.warn(
                  "[lightpairs] {} light at {} differs: answers {} and {}, light {}, told {} and {} positions",
                  type,
                  pos,
                  answers[0],
                  answers[1],
                  light ? "same" : "differs",
                  vanilla.size(),
                  ours.size()
               );
            }

            String kind = cold ? "0 nothing to do, cold" : (!work ? "0 nothing to do" : (ns[0] < 2000000L ? "1 up to 2 ms" : "2 longer"));

            for (String who : !cold && (!work || ns[0] < 2000000L) ? new String[]{label} : new String[]{label, "all"}) {
               for (String order : new String[]{"", oursFirst ? ", ours first" : ", vanilla first"}) {
                  TIMES.computeIfAbsent(who + ", " + kind + order, k -> new ArrayList<>()).add(ns);
               }
            }

            if (work && ns[0] >= 2000000L) {
               LOGGER.info(
                  String.format(
                     Locale.ROOT,
                     "[lightpairs] %s: %s light at y %d, vanilla %.2f ms, ours %.2f ms (%s first), %d positions written",
                     label,
                     type,
                     pos.m_62825721(),
                     ns[0] / 1000000.0,
                     ns[1] / 1000000.0,
                     oursFirst ? "ours" : "vanilla",
                     vanilla.size()
                  )
               );
            }
         }

         if (work) {
            after[0].restore();
            LightMemo.changed();
         }

         for (C_32594356 p : vanilla) {
            w.m_00384111(p);
         }

         return answers[0] == 1;
      } else {
         return null;
      }
   }

   private static void flush() {
      flushed++;

      for (int i = 0; i < FLUSH.length; i += 64) {
         FLUSH[i] = (byte)flushed;
      }
   }

   private static TreeSet<String> sections(List<C_32594356> positions) {
      TreeSet<String> s = new TreeSet<>();

      for (C_32594356 p : positions) {
         for (int x = p.m_32364273() - 1 >> 4; x <= p.m_32364273() + 1 >> 4; x++) {
            for (int y = p.m_62825721() - 1 >> 4; y <= p.m_62825721() + 1 >> 4; y++) {
               for (int z = p.m_23514936() - 1 >> 4; z <= p.m_23514936() + 1 >> 4; z++) {
                  s.add(x + " " + y + " " + z);
               }
            }
         }
      }

      return s;
   }

   public static void tick(C_64041439 w) {
      if (++ticks % 400 == 0) {
         report();
      }

      if (STORIES && ticks >= 200 && Minecraft.m_20213497().f_28396371 != null) {
         if (step == 0) {
            C_32594356 p = new C_32594356(Minecraft.m_20213497().f_28396371);
            ground = new C_32594356(p.m_32364273() - 32, Math.min(200, p.m_62825721() + 14), p.m_23514936() + 3);

            for (int i = -1; i <= 64; i++) {
               if (w.m_77852500(ground.m_78204897(i, 0, 0)).m_41958956() != C_53524147.f_11276734) {
                  return;
               }
            }
         }

         int s = step;
         if (s < 128) {
            change(w, "row of blocks", s < 64 ? s : 127 - s, s < 64, C_53524147.f_55862445);
         } else {
            int part;
            if ((part = s - 128) < 32) {
               change(w, "torch", part / 2 * 3, (part & 1) == 0, C_53524147.f_49757434);
            } else if ((part = s - 128 - 32) < 32) {
               change(w, "water", part / 2 * 3, (part & 1) == 0, C_53524147.f_21368115);
            } else if (s - 128 - 64 < 48) {
               wrongLight(w, ground.m_78204897(RANDOM.nextInt(64), -RANDOM.nextInt(16), RANDOM.nextInt(9) - 4));
            }
         }

         step = s + 1 >= 240 ? 0 : s + 1;
      }
   }

   private static void change(C_64041439 w, String story, int along, boolean place, C_81592558 block) {
      C_15815210 s = place ? block.m_52891069() : C_53524147.f_11276734.m_52891069();
      label = story;

      try {
         w.m_38188749(ground.m_78204897(along, 0, 0), s, 2);
      } finally {
         label = "game";
      }
   }

   private static void wrongLight(C_64041439 w, C_32594356 middle) {
      int reach = 4 + RANDOM.nextInt(11);
      boolean dark = RANDOM.nextInt(3) == 0;

      for (C_32594356 p : C_32594356.m_81842564(middle.m_78204897(-reach, -reach, -reach), middle.m_78204897(reach, reach, reach))) {
         int d = Math.abs(p.m_32364273() - middle.m_32364273())
            + Math.abs(p.m_62825721() - middle.m_62825721())
            + Math.abs(p.m_23514936() - middle.m_23514936());
         if (d <= reach && p.m_62825721() >= 0 && p.m_62825721() < 256 && w.m_41814513(p).m_38475086()[p.m_62825721() >> 4] != null) {
            w.m_35880932(C_92766678.f_19924308, p, dark ? 0 : Math.max(0, reach - d));
         }
      }

      label = "wrong light";

      try {
         w.m_35797881(C_92766678.f_19924308, middle);
      } finally {
         label = "game";
      }
   }

   private static void report() {
      LOGGER.info("[lightpairs] {} searches compared so far, {} of them with something to do, {} different", compared, searched, different);
      TIMES.forEach(
         (k, v) -> {
            long[] vanilla = v.stream().mapToLong(n -> n[0]).sorted().toArray();
            long[] ours = v.stream().mapToLong(n -> n[1]).sorted().toArray();
            double[] ratio = v.stream().mapToDouble(n -> (double)n[1] / n[0]).sorted().toArray();
            LOGGER.info(
               String.format(
                  Locale.ROOT,
                  "[lightpairs] %s: %d pairs so far; median vanilla %.1f us, ours %.1f us, of each pair %.1f%%; mean without the slowest 0.1%% %.1f and %.1f ns (%.1f%%); sums %.2f and %.2f ms; longest %.2f and %.2f ms",
                  k,
                  vanilla.length,
                  vanilla[vanilla.length / 2] / 1000.0,
                  ours[ours.length / 2] / 1000.0,
                  100.0 * ratio[ratio.length / 2],
                  mean(vanilla),
                  mean(ours),
                  100.0 * mean(ours) / mean(vanilla),
                  Arrays.stream(vanilla).sum() / 1000000.0,
                  Arrays.stream(ours).sum() / 1000000.0,
                  vanilla[vanilla.length - 1] / 1000000.0,
                  ours[ours.length - 1] / 1000000.0
               )
            );
         }
      );
   }

   private static double mean(long[] sorted) {
      return Arrays.stream(sorted, 0, Math.max(1, sorted.length - (sorted.length + 999) / 1000)).average().orElse(0.0);
   }

   public static long[] testCounts() {
      return new long[]{compared, different};
   }

   private static final class State {
      private final C_14917579[] chunks = new C_14917579[25];
      private final byte[][] light = new byte[800][];
      private final int[][] heights = new int[25][];
      private final int[][] rain = new int[25][];
      private final int[] lowest = new int[25];

      State(C_64041439 w, C_32594356 pos) {
         for (int c = 0; c < this.chunks.length; c++) {
            C_14917579 chunk = w.m_27928573((pos.m_32364273() >> 4) + c / 5 - 2, (pos.m_23514936() >> 4) + c % 5 - 2);
            if (chunk.getClass() == C_14917579.class) {
               this.chunks[c] = chunk;
               this.heights[c] = (int[])chunk.m_26512460().clone();
               this.rain[c] = (int[])((ChunkLightPairsAccessor)chunk).aetheris$rainHeights().clone();
               this.lowest[c] = ((ChunkLightPairsAccessor)chunk).aetheris$lowestHeight();
               C_56057114[] s = chunk.m_38475086();

               for (int y = 0; y < 16; y++) {
                  if (s[y] != null) {
                     this.light[c * 32 + y * 2] = (byte[])s[y].m_43392600().m_83649283().clone();
                     this.light[c * 32 + y * 2 + 1] = s[y].m_00079949() == null ? null : (byte[])s[y].m_00079949().m_83649283().clone();
                  }
               }
            }
         }
      }

      void restore() {
         for (int c = 0; c < this.chunks.length; c++) {
            if (this.chunks[c] != null) {
               System.arraycopy(this.heights[c], 0, this.chunks[c].m_26512460(), 0, 256);
               System.arraycopy(this.rain[c], 0, ((ChunkLightPairsAccessor)this.chunks[c]).aetheris$rainHeights(), 0, 256);
               ((ChunkLightPairsAccessor)this.chunks[c]).aetheris$lowestHeight(this.lowest[c]);
               C_56057114[] s = this.chunks[c].m_38475086();

               for (int y = 0; y < 16; y++) {
                  byte[] block = this.light[c * 32 + y * 2];
                  if (block == null) {
                     s[y] = null;
                  } else {
                     if (s[y] == null) {
                        s[y] = new C_56057114(y << 4, this.light[c * 32 + y * 2 + 1] != null);
                     }

                     System.arraycopy(block, 0, s[y].m_43392600().m_83649283(), 0, block.length);
                     if (this.light[c * 32 + y * 2 + 1] != null) {
                        System.arraycopy(this.light[c * 32 + y * 2 + 1], 0, s[y].m_00079949().m_83649283(), 0, block.length);
                     }
                  }
               }
            }
         }
      }

      boolean same(LightPairs.State o) {
         return Arrays.equals((Object[])this.chunks, (Object[])o.chunks)
            && Arrays.deepEquals(this.light, o.light)
            && Arrays.deepEquals(this.heights, o.heights)
            && Arrays.deepEquals(this.rain, o.rain)
            && Arrays.equals(this.lowest, o.lowest);
      }
   }
}
