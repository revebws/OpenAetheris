package dev.aetheris.mc189.perf.chunk;

import java.util.concurrent.atomic.AtomicBoolean;

public final class TerrainScan {
   private static final AtomicBoolean MARKED = new AtomicBoolean(true);
   private static long walks;
   private static long skips;

   private TerrainScan() {
   }

   public static void marked() {
      MARKED.set(true);
   }

   public static boolean mustWalk(boolean queueEmpty, boolean listUnchanged) {
      boolean marked = MARKED.getAndSet(false);
      boolean walk = marked || !queueEmpty || !listUnchanged;
      if (walk) {
         walks++;
      } else {
         skips++;
      }

      return walk;
   }

   public static long walks() {
      return walks;
   }

   public static long skips() {
      return skips;
   }
}
