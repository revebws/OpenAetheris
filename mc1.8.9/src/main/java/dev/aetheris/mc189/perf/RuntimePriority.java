package dev.aetheris.mc189.perf;

import dev.aetheris.arc.api.ArcThreads;
import java.nio.file.Path;
import java.util.Locale;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class RuntimePriority {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final String MODE = System.getProperty("aetheris.threads.runtime", "auto");
   private static final boolean SCAN_LOG = Boolean.getBoolean("aetheris.diag.runtimeScanLog");
   private static final int UNSET = Integer.MIN_VALUE;
   private static ArcThreads threads;
   private static int jitLevel = Integer.MIN_VALUE;
   private static int gcLevel = Integer.MIN_VALUE;
   private static String state = "off";
   private static volatile boolean jitBelow;

   private RuntimePriority() {
   }

   public static void start() {
      int cpus = Runtime.getRuntime().availableProcessors();
      if ("normal".equals(MODE) || "auto".equals(MODE) && cpus <= 2) {
         if (Runtime.version().feature() >= 22 && System.getProperty("os.name", "").toLowerCase(Locale.ROOT).startsWith("windows")) {
            jitLevel = level(System.getProperty("aetheris.threads.runtime.jit", "below"));
            gcLevel = level(System.getProperty("aetheris.threads.runtime.gc", "normal"));
            String dll = System.getProperty("aetheris.arc.dll");

            try {
               Class<?> f = Class.forName("dev.aetheris.arc.ArcThreadsFactory", true, RuntimePriority.class.getClassLoader());
               threads = (ArcThreads)f.getMethod("open", Path.class).invoke(null, dll != null && !dll.isEmpty() ? Path.of(dll) : null);
            } catch (Throwable var4) {
               state = "unavailable: " + var4;
               LOGGER.info("[threads] runtime thread priorities {}", state);
               return;
            }

            state = "jit " + name(jitLevel) + ", gc " + name(gcLevel);
            jitBelow = jitLevel == -1 || jitLevel == -2;
            int n = apply();
            LOGGER.info("[threads] runtime threads: {}; {} set; {}", state, n, threads.describe());
            Thread t = new Thread(RuntimePriority::rescanLoop, "Aetheris runtime priority");
            t.setDaemon(true);
            t.start();
         } else {
            state = "off (needs Java 22+ on Windows)";
         }
      } else {
         state = "off (" + MODE + ", " + cpus + " logical processors)";
      }
   }

   private static int level(String v) {
      return switch (v) {
         case "lowest" -> -2;
         case "below" -> -1;
         case "normal" -> 0;
         default -> Integer.MIN_VALUE;
      };
   }

   private static String name(int level) {
      return level == -2 ? "lowest" : (level == -1 ? "below normal" : (level == 0 ? "normal" : "unchanged"));
   }

   private static int apply() {
      int n = 0;
      boolean rescan = true;
      if (jitLevel != Integer.MIN_VALUE) {
         n += Math.max(0, threads.priority(1, jitLevel, true));
         rescan = false;
      }

      if (gcLevel != Integer.MIN_VALUE) {
         n += Math.max(0, threads.priority(2, gcLevel, rescan));
      }

      return n;
   }

   private static void rescanLoop() {
      long[] waits = new long[]{1000L, 4000L, 10000L};
      int i = 0;

      while (true) {
         try {
            Thread.sleep(i < waits.length ? waits[i] : 30000L);
         } catch (InterruptedException var4) {
            return;
         }

         long t0 = System.nanoTime();
         apply();
         if (i == 2) {
            LOGGER.info("[threads] runtime threads after 15 s: {}", threads.describe());
         } else if (SCAN_LOG) {
            LOGGER.info("[threads] rescan at unix {} ms took {} us: {}", System.currentTimeMillis(), (System.nanoTime() - t0) / 1000L, threads.describe());
         }

         i++;
      }
   }

   public static boolean jitBelowNormal() {
      return jitBelow;
   }

   public static String state() {
      return state;
   }
}
