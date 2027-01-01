package dev.aetheris.mc1710.perf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class Opt {
   private static final String MIXIN_PACKAGE = "dev.aetheris.mc1710.perf.mixin.";
   private static final Set<String> APPLIED = ConcurrentHashMap.newKeySet();

   private Opt() {
   }

   public static boolean perfEnabled() {
      return !"false".equalsIgnoreCase(System.getProperty("aetheris.perf"));
   }

   public static boolean enabled(String name) {
      return perfEnabled() && !"false".equalsIgnoreCase(System.getProperty("aetheris.opt." + name));
   }

   static String nameOf(String mixinClassName) {
      if (!mixinClassName.startsWith("dev.aetheris.mc1710.perf.mixin.")) {
         return null;
      } else {
         String rest = mixinClassName.substring("dev.aetheris.mc1710.perf.mixin.".length());
         int dot = rest.indexOf(46);
         return dot > 0 ? rest.substring(0, dot) : null;
      }
   }

   static void markApplied(String name) {
      APPLIED.add(name);
   }

   public static List<String> applied() {
      List<String> out = new ArrayList<>(APPLIED);
      Collections.sort(out);
      return out;
   }
}
