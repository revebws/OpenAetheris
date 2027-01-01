package dev.aetheris.mc189.startup;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class StartupTimeline {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   public static final boolean TRACE = Boolean.getBoolean("aetheris.startup.trace");
   private static final Map<String, Long> MARKS = new LinkedHashMap<>();
   private static final List<String> PHASES = new ArrayList<>();
   private static final String LOG_FILE = System.getProperty("aetheris.startuplog");
   private static boolean titleReported;
   private static boolean worldReported;
   private static Runnable atTitle;

   private StartupTimeline() {
   }

   public static long nowMicros() {
      return micros(Instant.now());
   }

   private static long micros(Instant i) {
      return i.getEpochSecond() * 1000000L + i.getNano() / 1000L;
   }

   private static Long parseClick(String v) {
      if (v != null && !v.isEmpty()) {
         try {
            return Math.round(Double.parseDouble(v) * 1000.0);
         } catch (NumberFormatException var2) {
            return null;
         }
      } else {
         return null;
      }
   }

   public static synchronized long sinceProcess() {
      Long from = MARKS.get("process");
      if (from == null) {
         from = MARKS.isEmpty() ? nowMicros() : MARKS.values().iterator().next();
      }

      return (nowMicros() - from) / 1000L;
   }

   public static synchronized boolean mark(String name) {
      if (MARKS.containsKey(name)) {
         return false;
      } else {
         MARKS.put(name, nowMicros());
         return true;
      }
   }

   public static synchronized boolean has(String name) {
      return MARKS.containsKey(name);
   }

   public static synchronized void phase(String name, long micros) {
      if (TRACE) {
         PHASES.add(name + "=" + micros);
      }
   }

   public static synchronized void atTitle(Runnable work) {
      atTitle = work;
   }

   public static void onLoopEnd(boolean titleScreen, boolean inWorld) {
      mark("firstFrame");
      if (titleScreen && mark("title") && !titleReported) {
         titleReported = true;
         report("title");
      }

      if (inWorld && mark("world") && !worldReported) {
         worldReported = true;
         report("world");
      }
   }

   private static synchronized void report(String reached) {
      if (TRACE) {
         ProcessHandle.current().info().totalCpuDuration().ifPresent(d -> phase("cpu." + reached, d.toNanos() / 1000L));
         if (atTitle != null) {
            atTitle.run();
            atTitle = null;
         }
      }

      Long base = MARKS.get("process");
      Long click = MARKS.get("click");
      StringBuilder line = new StringBuilder("Startup (").append(reached).append(" reached), seconds since process start:");

      for (Entry<String, Long> e : MARKS.entrySet()) {
         if (!e.getKey().equals("process") && !e.getKey().equals("click") && base != null) {
            line.append(' ').append(e.getKey()).append(' ').append(sec(e.getValue() - base));
         }
      }

      if (click != null && base != null) {
         line.append("; launcher Play click to process start ")
            .append(sec(base - click))
            .append(", Play click to ")
            .append(reached)
            .append(' ')
            .append(sec(MARKS.get(reached) - click));
      }

      LOGGER.info(line.toString());
      if (TRACE && !PHASES.isEmpty()) {
         LOGGER.info("Startup phases (us): {}", String.join(" ", PHASES));
      }

      write();
   }

   private static String sec(long micros) {
      return String.format(Locale.ROOT, "%.3f", micros / 1000000.0);
   }

   private static void write() {
      if (LOG_FILE != null && !LOG_FILE.isEmpty()) {
         StringBuilder j = new StringBuilder("{\"pid\":").append(ProcessHandle.current().pid()).append(",\"marks_us\":{");
         boolean first = true;

         for (Entry<String, Long> e : MARKS.entrySet()) {
            j.append(first ? "" : ",").append('"').append(e.getKey()).append("\":").append(e.getValue());
            first = false;
         }

         j.append("},\"phases_us\":{");
         first = true;

         for (String p : PHASES) {
            int eq = p.lastIndexOf(61);
            j.append(first ? "" : ",").append('"').append(p, 0, eq).append("\":").append(p.substring(eq + 1));
            first = false;
         }

         j.append("}}\n");

         try {
            Path out = Paths.get(LOG_FILE);
            Path dir = out.toAbsolutePath().getParent();
            if (dir != null) {
               Files.createDirectories(dir);
            }

            Path tmp = out.resolveSibling(out.getFileName() + ".tmp");
            Files.write(tmp, j.toString().getBytes(StandardCharsets.UTF_8));
            Files.move(tmp, out, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (RuntimeException | IOException var5) {
            LOGGER.warn("cannot write the startup log {}: {}", LOG_FILE, var5.toString());
         }
      }
   }

   static {
      Long click = parseClick(System.getProperty("aetheris.launch.t0"));
      if (click != null) {
         MARKS.put("click", click);
      }

      try {
         ProcessHandle.current().info().startInstant().ifPresent(i -> MARKS.put("process", micros(i)));
      } catch (RuntimeException var2) {
      }
   }
}
