package dev.aetheris.mc189.diag;

import java.util.Arrays;
import java.util.Locale;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class FrameCost {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.frameCost");
   public static boolean rowOn = true;
   private static final int WINDOW = 4000;
   private static final FrameCost.Item[] ITEMS = FrameCost.Item.values();
   private static final long[][][] NS = ON ? new long[ITEMS.length][2][4000] : null;
   private static final int[][] N = new int[ITEMS.length][2];
   private static final int[] RUNS = new int[ITEMS.length];

   private FrameCost() {
   }

   private static int side(FrameCost.Item item) {
      int run = RUNS[item.ordinal()];
      return 150 >>> ((item == FrameCost.Item.ENTITY_LOOP ? run >> 3 : run) & 7) & 1;
   }

   public static boolean use(FrameCost.Item item, boolean enabled) {
      return enabled && rowOn && (!ON || side(item) == 1);
   }

   public static long begin() {
      return ON ? System.nanoTime() : 0L;
   }

   public static void end(FrameCost.Item item, long t0) {
      end(item, item, t0);
   }

   public static void end(FrameCost.Item item, FrameCost.Item of, long t0) {
      if (ON) {
         long ns = System.nanoTime() - t0;
         int i = item.ordinal();
         int s = side(of);
         if (N[i][s] < 4000) {
            NS[i][s][N[i][s]++] = ns;
         }

         if (++RUNS[i] % 4000 == 0) {
            LOGGER.info("[framecost] {}: off {}, on {}", item, stats(i, 0), stats(i, 1));
            N[i][0] = 0;
            N[i][1] = 0;
         }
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

         return String.format(Locale.ROOT, "median %.1f mean %.1f p90 %.1f us (%d runs)", v[n / 2] / 1000.0, sum / 1000.0 / n, v[n * 9 / 10] / 1000.0, n);
      }
   }

   public static enum Item {
      LABEL_FLUSH,
      ENTITY_LOOP,
      ENTITY_SECTIONS;
   }
}
