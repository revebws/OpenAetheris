package dev.aetheris.mc189.perf;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.TreeMap;
import java.util.Map.Entry;

public final class BakedOpts {
   private static final String YES = "+ ";
   private static final String NO = "- ";
   private static final String OPT = "opt ";

   private BakedOpts() {
   }

   public static void begin() {
      RendererCheck.begin();
   }

   public static void handOver() {
      RendererCheck.handOver();
   }

   public static List<String> record() {
      List<String> out = new ArrayList<>();

      for (Entry<String, Boolean> e : new TreeMap<>(PerfMixinPlugin.DECIDED).entrySet()) {
         out.add((e.getValue() ? "+ " : "- ") + e.getKey());
      }

      for (String opt : Opt.applied()) {
         out.add("opt " + opt);
      }

      return out;
   }

   public static String differs(Collection<String> record) {
      List<String> asked = new PerfMixinPlugin().getMixins();

      for (String m : asked == null ? List.<String>of() : asked) {
         if (!record.contains("+ dev.aetheris.mc189.perf.mixin." + m)) {
            return m + " is asked for";
         }
      }

      for (String line : record) {
         boolean yes = line.startsWith("+ ");
         if ((yes || line.startsWith("- ")) && PerfMixinPlugin.wanted(line.substring("+ ".length())) != yes) {
            return line.substring("+ ".length()) + (yes ? " is not wanted now" : " is wanted now");
         }
      }

      return null;
   }

   public static void take(Collection<String> record) {
      for (String line : record) {
         if (line.startsWith("opt ")) {
            Opt.markApplied(line.substring("opt ".length()));
         }
      }
   }
}
