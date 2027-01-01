package dev.aetheris.mc189.arc;

import java.util.concurrent.atomic.AtomicInteger;

public final class SceneLooks {
   private static final boolean ON = !"false".equals(System.getProperty("aetheris.diag.tickSceneLooks"));
   private static final AtomicInteger BEGUN = new AtomicInteger();
   private static final AtomicInteger DONE = new AtomicInteger();

   private SceneLooks() {
   }

   public static void begin() {
      BEGUN.incrementAndGet();
   }

   public static void end() {
      DONE.incrementAndGet();
   }

   static void changed() {
      begin();
      end();
   }

   static int done() {
      return ON ? DONE.get() : 0;
   }

   static boolean settled(int seen) {
      return !ON || BEGUN.get() == seen;
   }
}
