package dev.aetheris.mc189.perf.font;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;
import java.util.HashSet;
import java.util.Set;

public final class HudGlyphs {
   public static final boolean ON = Opt.enabled("hudglyphs");
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.hudGlyphsAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.hudGlyphsCheck");
   public static final boolean COUNT = AB || CHECK;
   private static long hits;
   private static long firsts;
   private static long records;
   private static long dynamic;
   private static long conflicts;
   private static long checks;
   private static long mismatches;
   private static final Set<String> SAMPLED = new HashSet<>();
   private static boolean rowOn = !AB;
   private static int row;

   private HudGlyphs() {
   }

   public static boolean on() {
      return rowOn;
   }

   public static void hit() {
      if (COUNT) {
         hits++;
      }
   }

   public static void first() {
      if (COUNT) {
         firsts++;
      }
   }

   public static void recorded() {
      if (COUNT) {
         records++;
      }
   }

   public static void dynamic(String text) {
      if (COUNT) {
         dynamic++;
      }

      if (CHECK) {
         sample("uncacheable", text, "");
      }
   }

   public static void conflict(String text, int keptX, int keptY, int x, int y) {
      if (COUNT) {
         conflicts++;
      }

      if (CHECK) {
         sample("conflict", text, " kept " + keptX + "," + keptY + " drawn " + x + "," + y);
      }
   }

   private static void sample(String what, String text, String detail) {
      if (SAMPLED.size() < 60 && SAMPLED.add(what + text)) {
         String shown = text.replace('§', '&');
         AetherisClient.LOGGER.info("[hudglyphs] {} len={} [{}]{}", what, text.length(), shown.length() > 48 ? shown.substring(0, 48) : shown, detail);
      }
   }

   public static void checked(boolean same) {
      checks++;
      if (!same) {
         mismatches++;
      }
   }

   public static long mismatches() {
      return mismatches;
   }

   public static String finishRow() {
      String fields = "," + (rowOn ? 1 : 0) + "," + hits + "," + firsts + "," + records + "," + dynamic + "," + conflicts + "," + checks + "," + mismatches;
      mismatches = 0L;
      checks = 0L;
      conflicts = 0L;
      dynamic = 0L;
      records = 0L;
      firsts = 0L;
      hits = 0L;
      if (AB) {
         row = row + 1 & 7;
         rowOn = (150 & 1 << row) != 0;
      }

      return fields;
   }
}
