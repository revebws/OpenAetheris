package dev.aetheris.system;

import com.sun.management.GarbageCollectorMXBean;
import com.sun.management.GcInfo;
import com.sun.management.HotSpotDiagnosticMXBean;
import com.sun.management.VMOption;
import java.lang.management.ManagementFactory;
import java.util.function.Consumer;

public final class HeapLimit {
   static final String OPTION = "SoftMaxHeapSize";
   static final long MIB = 1048576L;
   static final long LEAST_MIB = 1024L;
   private static final long STEP_MIB = 128L;
   private static final long LOOK_MS = 500L;

   private HeapLimit() {
   }

   static long limit(long alive, long max) {
      long wanted = Math.max(1024L, (2L * alive + 128L - 1L) / 128L * 128L);
      return Math.min(wanted, max);
   }

   static long next(long now, long left, boolean full, long max) {
      return !full && 3L * left <= 2L * now ? now : limit(left, max);
   }

   public static void start(Consumer<String> log) {
      Thread t = new Thread(() -> {
         try {
            follow(log);
         } catch (InterruptedException var2) {
         } catch (LinkageError | RuntimeException var3) {
            log.accept("off: " + var3);
         }
      }, "Aetheris heap limit");
      t.setDaemon(true);
      t.setPriority(1);
      t.start();
   }

   private static void follow(Consumer<String> log) throws InterruptedException {
      GarbageCollectorMXBean major = cycles("ZGC Major Cycles");
      GarbageCollectorMXBean minor = cycles("ZGC Minor Cycles");
      if (major == null) {
         log.accept("off: the collector is not ZGC");
      } else {
         HotSpotDiagnosticMXBean vm = ManagementFactory.getPlatformMXBean(HotSpotDiagnosticMXBean.class);
         VMOption option = vm.getVMOption("SoftMaxHeapSize");
         long max = Runtime.getRuntime().maxMemory() / 1048576L;
         if (option.isWriteable() && Long.parseLong(option.getValue()) / 1048576L == max) {
            long now = max;
            long highest = 0L;
            long next = limit(left(major), max);
            long majors = major.getCollectionCount();
            long minors = minor == null ? 0L : minor.getCollectionCount();

            while (true) {
               if (next != now) {
                  vm.setVMOption("SoftMaxHeapSize", Long.toString(next * 1048576L));
                  now = next;
                  if (next > highest) {
                     highest = next;
                     log.accept("cleaned from " + next + " MiB on, of " + max);
                  }
               }

               Thread.sleep(500L);
               long count = major.getCollectionCount();
               if (count != majors) {
                  majors = count;
                  next = next(now, left(major), true, max);
               }

               if (minor != null && (count = minor.getCollectionCount()) != minors) {
                  minors = count;
                  next = next(next, left(minor), false, max);
               }
            }
         }

         log.accept("off: SoftMaxHeapSize is " + option.getValue());
      }
   }

   private static GarbageCollectorMXBean cycles(String name) {
      for (GarbageCollectorMXBean b : ManagementFactory.getPlatformMXBeans(GarbageCollectorMXBean.class)) {
         if (b.getName().equals(name)) {
            return b;
         }
      }

      return null;
   }

   private static long left(GarbageCollectorMXBean cycles) {
      GcInfo last = cycles.getLastGcInfo();
      return last == null
         ? 0L
         : last.getMemoryUsageAfterGc().entrySet().stream().filter(e -> e.getKey().startsWith("ZGC")).mapToLong(e -> e.getValue().getUsed()).sum() / 1048576L;
   }
}
