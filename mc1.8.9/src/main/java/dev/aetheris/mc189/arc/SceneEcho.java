package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;
import java.util.Locale;

public final class SceneEcho {
   private static final int MODE = !Opt.tickSceneRequested()
      ? 0
      : Integer.getInteger("aetheris.diag.sceneEcho", !TickScene.CHECK && !ScenePairs.ON && !EntityAbShot.ON ? 0 : 1);
   private static ArcRenderer applied;
   private static long read;
   private static long wrong;
   private static long pastRead;
   private static long pastWrong;
   private static long pastLists;
   private static long pastOffUm;
   private static ArcStats last;

   private SceneEcho() {
   }

   static void apply(ArcRenderer r) {
      if (MODE != 0 && r != applied && r != null) {
         applied = r;
         read = 0L;
         wrong = 0L;
         past();
         if (!r.tune(46, MODE)) {
            AetherisClient.LOGGER.warn("[tickscene] this renderer does not read the scene's view back");
         }
      }
   }

   private static void past() {
      if (last != null) {
         pastRead = pastRead + last.sceneViewsRead;
         pastWrong = pastWrong + last.sceneViewsWrong;
         pastLists = pastLists + last.sceneListsWrong;
         pastOffUm = Math.max(pastOffUm, last.sceneViewOffUm);
         last = null;
      }
   }

   public static void renew() {
      stats();
      applied = null;
   }

   private static ArcStats stats() {
      ArcStats s = MODE != 0 && applied != null ? ArcFrame.traceStats() : null;
      if (s != null) {
         last = s;
      }

      return s;
   }

   static String columns() {
      ArcStats s = stats();
      if (s == null) {
         return ",0,0,0";
      } else {
         long bad = s.sceneViewsWrong + s.sceneListsWrong;
         String c = "," + (s.sceneViewsRead - read) + "," + (bad - wrong) + "," + s.sceneViewOffUm;
         read = s.sceneViewsRead;
         wrong = bad;
         return c;
      }
   }

   public static String text() {
      ArcStats s = stats();
      return s == null
         ? "views not read back"
         : String.format(
            Locale.ROOT,
            "%d views read back, %d wrong, %d lists wrong, at most %.4f m off, the last one %.4f at %.4f",
            s.sceneViewsRead,
            s.sceneViewsWrong,
            s.sceneListsWrong,
            s.sceneViewOffUm * 1.0E-6,
            Float.intBitsToFloat((int)s.sceneViewSaw),
            Float.intBitsToFloat((int)(s.sceneViewSaw >>> 32))
         );
   }

   public static void report() {
      SceneRounds.report();
      SceneTagCheck.report();
      if (MODE != 0) {
         stats();
         long sorted = last == null ? 0L : last.sceneSorted;
         long apart = last == null ? 0L : last.sceneApart;
         past();
         AetherisClient.LOGGER
            .info(
               "[tickscene] all views of this launch: {} compared, {} wrong, {} lists of visible parts wrong, at most {} m off (view in {})",
               pastRead,
               pastWrong,
               pastLists,
               String.format(Locale.ROOT, "%.4f", pastOffUm * 1.0E-6),
               MODE == 2 ? "constants" : "a buffer"
            );
         AetherisClient.LOGGER
            .info("[tickscene] the last renderer worked out the order of the entities {} times and refused {} lists; {}", sorted, apart, TickScene.lists());
      }
   }
}
