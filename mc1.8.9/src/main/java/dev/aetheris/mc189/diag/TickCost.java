package dev.aetheris.mc189.diag;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.Arrays;
import java.util.Locale;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class TickCost {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.tickCost");
   public static final boolean ENTITY_PARTS = System.getProperty("aetheris.diag.tickCost.only") == null;
   public static boolean inEntity;
   public static boolean rowOn = true;
   private static final int WINDOW = 400;
   private static final TickCost.Item[] ITEMS = TickCost.Item.values();
   private static final long[][][] NS = ON ? new long[ITEMS.length][2][400] : null;
   private static final int[][] N = new int[ITEMS.length][2];
   private static final long[] CUR = new long[ITEMS.length];
   private static final boolean[] RAN = new boolean[ITEMS.length];
   private static final long[] LAST = new long[ITEMS.length];
   private static final long[] PARTS = new long[ITEMS.length];
   private static final int LONGEST = 5;
   private static final long[] LONG_NS = new long[5];
   private static final String[] LONG_LINE = new String[5];
   private static final int[] WAS = new int[3];
   private static final int[] IS = new int[3];
   private static long gcMillis = -1L;
   private static int tick;
   private static int side = 1;
   private static final String ONLY = System.getProperty("aetheris.diag.tickCost.only");
   private static long afterStart;
   private static int afterSide;
   private static long start;

   private TickCost() {
   }

   public static boolean use(boolean enabled) {
      return use(enabled, ONLY == null);
   }

   public static boolean use(boolean enabled, boolean switched) {
      return enabled && rowOn && (!ON || !switched || side == 1);
   }

   public static boolean switched(String opt) {
      return ONLY == null || ONLY.equals(opt);
   }

   public static long begin() {
      return ON ? System.nanoTime() : 0L;
   }

   public static void end(TickCost.Item item, long t0) {
      if (ON) {
         CUR[item.ordinal()] += System.nanoTime() - t0;
         RAN[item.ordinal()] = true;
         PARTS[item.ordinal()]++;
      }
   }

   public static void tickStart() {
      start = System.nanoTime();
   }

   public static void tickEnd() {
      end(TickCost.Item.TICK, start);
      longest();

      for (int i = 0; i < ITEMS.length; i++) {
         if (RAN[i] && N[i][side] < 400) {
            NS[i][side][N[i][side]++] = CUR[i];
         }

         LAST[i] = CUR[i];
         CUR[i] = 0L;
         RAN[i] = false;
      }

      afterSide = side;
      tick++;
      side = 150 >>> (tick & 7) & 1;
      if (tick % 400 == 0) {
         report();
      }

      afterStart = System.nanoTime();
   }

   static void lastTick(StringBuilder b) {
      for (int i = 0; i < ITEMS.length; i++) {
         if (LAST[i] >= 200000L && ITEMS[i] != TickCost.Item.TICK) {
            b.append(ITEMS[i].name()).append('=').append(LAST[i] / 10000L / 100.0).append(' ');
         }
      }
   }

   public static void frameEnd() {
      if (afterStart != 0L) {
         int i = TickCost.Item.FRAME_AFTER.ordinal();
         if (N[i][afterSide] < 400) {
            NS[i][afterSide][N[i][afterSide]++] = System.nanoTime() - afterStart;
            PARTS[i]++;
         }

         afterStart = 0L;
      }
   }

   private static void longest() {
      TickWorld.count(IS);
      long gc = 0L;

      for (GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) {
         gc += Math.max(0L, b.getCollectionTime());
      }

      long ns = CUR[TickCost.Item.TICK.ordinal()];
      int at = 0;

      for (int i = 1; i < 5; i++) {
         at = LONG_NS[i] < LONG_NS[at] ? i : at;
      }

      if (ns > LONG_NS[at]) {
         StringBuilder s = new StringBuilder(String.format(Locale.ROOT, "%.2f ms (%s):", ns / 1000000.0, side == 1 ? "on" : "off"));

         for (TickCost.Item i : ITEMS) {
            if (i != TickCost.Item.TICK && CUR[i.ordinal()] >= 50000L) {
               s.append(String.format(Locale.ROOT, " %s %.2f,", i, CUR[i.ordinal()] / 1000000.0));
            }
         }

         s.append(
            String.format(
               Locale.ROOT,
               " collector since the last tick %d ms; entities %d (%+d), players %d (%+d), particles %d (%+d)",
               gcMillis < 0L ? 0L : gc - gcMillis,
               IS[0],
               IS[0] - WAS[0],
               IS[1],
               IS[1] - WAS[1],
               IS[2],
               IS[2] - WAS[2]
            )
         );
         LONG_NS[at] = ns;
         LONG_LINE[at] = s.toString();
      }

      gcMillis = gc;
      System.arraycopy(IS, 0, WAS, 0, IS.length);
   }

   private static void report() {
      for (int k = 0; k < 5; k++) {
         int at = 0;

         for (int i = 1; i < 5; i++) {
            at = LONG_NS[i] > LONG_NS[at] ? i : at;
         }

         if (LONG_NS[at] > 0L) {
            LOGGER.info("[tickcost] long tick {}", LONG_LINE[at]);
         }

         LONG_NS[at] = 0L;
      }

      long c0 = System.nanoTime();

      for (int i = 0; i < 1000; i++) {
         c0 += System.nanoTime() & 0L;
      }

      LOGGER.info("[tickcost] one reading of the clock: {} ns", (System.nanoTime() - c0) / 1000L);

      for (int i = 0; i < ITEMS.length; i++) {
         if (N[i][0] > 0 || N[i][1] > 0) {
            LOGGER.info("[tickcost] {}: off {}, on {}, {} parts a tick", ITEMS[i], stats(i, 0), stats(i, 1), PARTS[i] / (N[i][0] + N[i][1]));
         }

         N[i][0] = 0;
         N[i][1] = 0;
         PARTS[i] = 0L;
      }
   }

   private static String stats(int item, int s) {
      int n = N[item][s];
      if (n == 0) {
         return "-";
      } else {
         long[] v = Arrays.copyOf(NS[item][s], n);
         Arrays.sort(v);
         long sum = 0L;

         for (long x : v) {
            sum += x;
         }

         return String.format(
            Locale.ROOT,
            "median %.1f mean %.1f p90 %.1f p99 %.1f longest %.1f us (%d ticks)",
            v[n / 2] / 1000.0,
            sum / 1000.0 / n,
            v[n * 9 / 10] / 1000.0,
            v[n * 99 / 100] / 1000.0,
            v[n - 1] / 1000.0,
            n
         );
      }
   }

   public static enum Item {
      TICK,
      UPDATE_BLOCKS,
      ACTIVE_RETAIN,
      CULL_TILES,
      DEAD_PARTICLES,
      FOG,
      STANDS,
      OTHER_PLAYERS,
      LIVING_BLOCKS,
      ENTITIES,
      PARTICLES,
      WORLD,
      FRAME_AFTER;
   }
}
