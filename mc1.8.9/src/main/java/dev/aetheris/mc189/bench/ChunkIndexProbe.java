package dev.aetheris.mc189.bench;

import java.util.concurrent.atomic.LongAdder;

public final class ChunkIndexProbe {
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.chunkIndexAB");
   public static final boolean CHECK = Boolean.getBoolean("aetheris.diag.chunkIndexCheck");
   public static final LongAdder hits = new LongAdder();
   public static final LongAdder misses = new LongAdder();
   public static final LongAdder errors = new LongAdder();
   public static final LongAdder loadedMisses = new LongAdder();
   private static volatile int row;
   private static volatile boolean observed;

   private ChunkIndexProbe() {
   }

   public static boolean enabled() {
      if (!AB) {
         return true;
      } else {
         int current = row;
         return current >= 5 && current < 15;
      }
   }

   public static void hit() {
      if (AB && !observed) {
         observed = true;
      }
   }

   public static String finish() {
      String fields = ","
         + (enabled() ? 1 : 0)
         + ","
         + (observed ? 1 : 0)
         + ","
         + hits.sum()
         + ","
         + misses.sum()
         + ","
         + errors.sum()
         + ","
         + loadedMisses.sum();
      row = (row + 1) % 20;
      observed = false;
      return fields;
   }
}
