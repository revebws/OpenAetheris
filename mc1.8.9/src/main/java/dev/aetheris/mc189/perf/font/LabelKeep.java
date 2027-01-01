package dev.aetheris.mc189.perf.font;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;

public final class LabelKeep {
   public static final boolean ON = Opt.enabled("labelkeep") && Opt.enabled("nametags") && Opt.enabled("fontbatch");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.labelKeepCheck");
   public static final int REFRESH = 64;
   public static boolean abOff;
   private static long checks;
   private static long differences;

   private LabelKeep() {
   }

   public static void check(boolean same, String what) {
      checks++;
      if (!same && differences++ == 0L) {
         AetherisClient.LOGGER.warn("[labelkeep] check {}: {} differs", checks, what);
      }

      if (checks == 1L || checks == 10000L || checks % 10000000L == 0L) {
         AetherisClient.LOGGER.info("[labelkeep] {} checks, {} differences", checks, differences);
      }
   }

   public interface Holder {
      String aetheris$tagText();

      LabelGlyphs.Run aetheris$tagRun();

      void aetheris$keepTag(String var1, LabelGlyphs.Run var2);
   }
}
