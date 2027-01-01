package dev.aetheris.mc189.bench;

import com.sun.management.ThreadMXBean;
import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;

final class AllocRow {
   static final boolean ON = Boolean.getBoolean("aetheris.diag.fpslog.alloc");
   private static final ThreadMXBean THREADS = ON ? (ThreadMXBean)ManagementFactory.getThreadMXBean() : null;
   private static long lastBytes = -1L;
   private static long lastCount;
   private static long lastMs;

   private AllocRow() {
   }

   static String finishRow() {
      long bytes = THREADS.getCurrentThreadAllocatedBytes();
      long count = 0L;
      long ms = 0L;

      for (GarbageCollectorMXBean gc : ManagementFactory.getGarbageCollectorMXBeans()) {
         String name = gc.getName();
         if (name.contains("Young") || name.contains("Scavenge") || name.contains("Copy") || name.contains("ParNew")) {
            count += Math.max(0L, gc.getCollectionCount());
            ms += Math.max(0L, gc.getCollectionTime());
         }
      }

      String f = lastBytes < 0L ? ",,," : "," + (bytes - lastBytes) + "," + (count - lastCount) + "," + (ms - lastMs);
      lastBytes = bytes;
      lastCount = count;
      lastMs = ms;
      return f;
   }
}
