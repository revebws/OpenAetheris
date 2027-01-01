package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.unmapped.C_42232651;

public final class WatchFallbacks {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.watchFallbacks");
   private static final long[] NO_ARRAY = new long[32];
   private static final long[] NO_ENTRY = new long[32];
   private static long outOfRange;
   private static final LongAdder OTHER_THREAD = new LongAdder();
   private static final Map<String, LongAdder> THREADS = new ConcurrentHashMap<>();
   private static int rows;
   private static final Map<Class<?>, long[]> CLASSES = new HashMap<>();

   private WatchFallbacks() {
   }

   public static void count(Object[] array, int id, C_42232651 owner) {
      if (Thread.currentThread() != CaptureFast.clientThread) {
         OTHER_THREAD.increment();
         THREADS.computeIfAbsent(Thread.currentThread().getName(), k -> new LongAdder()).increment();
      } else if ((id & -32) != 0) {
         outOfRange++;
      } else {
         if (array == null) {
            NO_ARRAY[id]++;
         } else {
            NO_ENTRY[id]++;
         }

         long[] c = CLASSES.computeIfAbsent(owner == null ? Void.class : owner.getClass(), k -> new long[2]);
         c[array == null ? 0 : 1]++;
      }
   }

   public static String finishRow() {
      long noArray = 0L;
      long noEntry = 0L;
      StringBuilder ids = new StringBuilder();

      for (int i = 0; i < 32; i++) {
         noArray += NO_ARRAY[i];
         noEntry += NO_ENTRY[i];
         if (NO_ARRAY[i] != 0L || NO_ENTRY[i] != 0L) {
            ids.append(' ').append(i).append(':').append(NO_ARRAY[i]).append('/').append(NO_ENTRY[i]);
         }

         NO_ARRAY[i] = 0L;
         NO_ENTRY[i] = 0L;
      }

      StringBuilder classes = new StringBuilder();

      for (Entry<Class<?>, long[]> e : CLASSES.entrySet()) {
         classes.append(' ').append(e.getKey().getSimpleName()).append(':').append(e.getValue()[0]).append('/').append(e.getValue()[1]);
      }

      CLASSES.clear();
      long other = OTHER_THREAD.sumThenReset();
      String f = "," + noArray + "," + other + "," + outOfRange + "," + noEntry;
      outOfRange = 0L;
      if (++rows % 20 == 0) {
         StringBuilder threads = new StringBuilder();

         for (Entry<String, LongAdder> e : THREADS.entrySet()) {
            threads.append(" '").append(e.getKey()).append("':").append(e.getValue().sumThenReset());
         }

         AetherisClient.LOGGER.info("[capfast] watcher fallbacks on other threads (last 20 rows):{}", threads);
      }

      if (noArray + noEntry != 0L) {
         AetherisClient.LOGGER.info("[capfast] watcher fallbacks (no array/no entry) by id:{}; by class:{}", ids, classes);
      }

      return f;
   }
}
