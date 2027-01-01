package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.AetherisClient;

public final class TuneAb {
   public static final int KEY = Integer.getInteger("aetheris.diag.tuneAB", -1);
   private static final long[][] LEVELS = levels(System.getProperty("aetheris.diag.tuneAB.levels", "").trim());
   public static final boolean LEVELED = LEVELS != null;
   public static final boolean AB = KEY >= 0 || LEVELED;
   private static final int BASE = Integer.getInteger("aetheris.diag.tuneAB.base", 0);
   private static int row;
   private static int rows;
   private static int applied = -1;
   private static int tried = -1;

   private TuneAb() {
   }

   private static long[][] levels(String s) {
      if (s.isEmpty()) {
         return null;
      } else {
         String[] level = s.split(",");
         long[][] out = new long[level.length][];

         for (int i = 0; i < level.length; i++) {
            String[] p = level[i].split("[:+]");
            out[i] = new long[p.length];

            for (int k = 0; k < p.length; k++) {
               out[i][k] = Long.decode(p[k].trim());
            }
         }

         return out;
      }
   }

   public static int side() {
      return applied;
   }

   static void apply(ArcRenderer r) {
      if (AB && r != null) {
         if (!LEVELED) {
            int want = (150 & 1 << row) != 0 ? 1 : 0;
            if (want != tried) {
               applied = r.tune(KEY, BASE + want) ? want : -1;
               tried = want;
            }
         } else {
            int want = Math.min(row, 2 * LEVELS.length - 1 - row);
            if (want != tried) {
               boolean ok = true;

               for (int k = 0; k + 1 < LEVELS[want].length; k += 2) {
                  ok &= r.tune((int)LEVELS[want][k], LEVELS[want][k + 1]);
               }

               applied = ok ? want : -1;
               tried = want;
            }
         }
      }
   }

   public static String finish() {
      String f = "," + (applied < 0 ? "" : Integer.toString(applied));
      row = (row + 1) % (LEVELED ? 2 * LEVELS.length : 8);
      if (++rows % 32 == 0) {
         for (String part : new String[]{terrainDescription(), description("fixed-key compat draws ")}) {
            if (part != null) {
               AetherisClient.LOGGER.info("[arc] tuneAB {}", part);
            }
         }
      }

      return f;
   }

   static String terrainDescription() {
      return description("terrain: ");
   }

   static String description(String name) {
      String d = ArcFrame.describeRenderer();
      int at = d == null ? -1 : d.indexOf(name);
      if (at < 0) {
         return null;
      } else {
         int end = d.indexOf(" | ", at);
         return d.substring(at, end < 0 ? d.length() : end);
      }
   }
}
