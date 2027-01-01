package dev.aetheris.mc189.diag;

import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcBridge;
import dev.aetheris.mc189.perf.PerfConfig;
import dev.aetheris.mc189.perf.present.PresentDefer;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;

public final class GlSyncCount {
   public static final boolean ON = PerfConfig.bool("aetheris.diag.glsync", false);
   private static final boolean SITES = PerfConfig.bool("aetheris.diag.glsync.sites", true);
   private static final int SITE_DEPTH = 7;
   private static final Map<String, long[]> total = new HashMap<>();
   private static final Map<String, long[]> sites = new HashMap<>();
   private static Thread gameThread;
   private static long otherThreadCalls;
   private static long rowStart;
   private static long rowLoops;
   private static long rowPresents;
   private static long rowCalls;
   private static long rowOther;
   private static long calls;
   private static BufferedWriter csv;
   private static Path sitesFile;
   private static boolean failed;
   private static ArcStats lastArc;

   private GlSyncCount() {
   }

   public static void hit(String name) {
      Thread t = Thread.currentThread();
      if (gameThread != null && t == gameThread) {
         long[] c = total.get(name);
         if (c == null) {
            c = new long[3];
            total.put(name, c);
         }

         c[0]++;
         calls++;
         if (SITES && (c[0] <= 16L || (c[0] & 511L) == 0L)) {
            c[2]++;
            String site = site();
            long[] s = sites.get(site);
            if (s == null) {
               s = new long[1];
               sites.put(site, s);
            }

            s[0]++;
         }
      } else {
         otherThreadCalls++;
      }
   }

   private static String site() {
      StackTraceElement[] st = new Throwable().getStackTrace();
      StringBuilder b = new StringBuilder();
      int n = 0;

      for (int i = 0; i < st.length && n < 7; i++) {
         String cls = st[i].getClassName();
         if (!cls.equals(GlSyncCount.class.getName()) && !cls.contains("diagglsync") && !st[i].getMethodName().contains("aetheris$glsync")) {
            if (n > 0) {
               b.append(" <- ");
            }

            String simple = cls.substring(cls.lastIndexOf(46) + 1);
            b.append(simple).append('.').append(st[i].getMethodName()).append(':').append(st[i].getLineNumber());
            n++;
         }
      }

      return b.toString();
   }

   public static void frame() {
      long now = System.nanoTime();
      if (gameThread == null) {
         gameThread = Thread.currentThread();
         init();
         rowStart = now;
         rowPresents = PresentDefer.presents();
      } else {
         rowLoops++;
         if (now - rowStart >= 1000000000L) {
            writeRow(now);
         }
      }
   }

   private static void init() {
      String base = System.getProperty("aetheris.diag.out");
      if (base == null || base.trim().isEmpty()) {
         base = System.getProperty("aetheris.fpslog");
      }

      if (base == null || base.trim().isEmpty()) {
         base = "aetheris-diag";
      }

      try {
         Path p = Paths.get(base.trim()).toAbsolutePath();
         if (p.getParent() != null) {
            Files.createDirectories(p.getParent());
         }

         csv = Files.newBufferedWriter(Paths.get(p + ".glsync.csv"), StandardCharsets.UTF_8);
         csv.write(
            "unix_ms,dt_ms,loop,presents,game_thread_calls,other_thread_calls,arc_frames,arc_ring_waits,arc_ring_wait_us,arc_acquire_us,arc_begin_us,arc_end_us,counts\n"
         );
         sitesFile = Paths.get(p + ".glsync-sites.txt");
         AetherisClient.LOGGER.info("[diag] GL sync-call counter on: {}.glsync.csv ({} calls before the first frame)", p, otherThreadCalls);
      } catch (IOException var2) {
         failed = true;
         AetherisClient.LOGGER.error("[diag] cannot write the GL sync-call counts", var2);
      }
   }

   private static void writeRow(long now) {
      long presents = PresentDefer.presents();
      if (!failed) {
         StringBuilder b = new StringBuilder();

         for (Entry<String, long[]> e : new TreeMap<>(total).entrySet()) {
            long d = e.getValue()[0] - e.getValue()[1];
            if (d > 0L) {
               b.append(b.length() == 0 ? "" : ";").append(e.getKey()).append(':').append(d);
            }

            e.getValue()[1] = e.getValue()[0];
         }

         try {
            ArcStats a = ArcBridge.statsOrNull();
            String arc = ",,,,,";
            if (a != null && lastArc != null && a.frames >= lastArc.frames) {
               arc = String.format(
                  Locale.ROOT,
                  "%d,%d,%.1f,%.1f,%.1f,%.1f",
                  a.frames - lastArc.frames,
                  a.ringWaits - lastArc.ringWaits,
                  (a.ringWaitNs - lastArc.ringWaitNs) / 1000.0,
                  (a.cpuAcquireNs - lastArc.cpuAcquireNs) / 1000.0,
                  (a.cpuBeginNs - lastArc.cpuBeginNs) / 1000.0,
                  (a.cpuEndNs - lastArc.cpuEndNs) / 1000.0
               );
            }

            lastArc = a;
            csv.write(
               String.format(
                  Locale.ROOT,
                  "%d,%.3f,%d,%d,%d,%d,%s,%s%n",
                  System.currentTimeMillis(),
                  (now - rowStart) / 1000000.0,
                  rowLoops,
                  presents - rowPresents,
                  calls - rowCalls,
                  otherThreadCalls - rowOther,
                  arc,
                  b
               )
            );
            csv.flush();
            if (SITES) {
               List<Entry<String, long[]>> l = new ArrayList<>(sites.entrySet());
               l.sort((x, y) -> Long.compare(y.getValue()[0], x.getValue()[0]));
               StringBuilder s = new StringBuilder("samples  site (first 16 calls of each method, then every 512th)\n");

               for (Entry<String, long[]> e : l) {
                  s.append(String.format(Locale.ROOT, "%7d  %s%n", e.getValue()[0], e.getKey()));
               }

               Files.write(sitesFile, s.toString().getBytes(StandardCharsets.UTF_8));
            }
         } catch (IOException var11) {
            failed = true;
            AetherisClient.LOGGER.error("[diag] GL sync-call count write failed, stopped", var11);
         }
      }

      rowStart = now;
      rowLoops = 0L;
      rowPresents = presents;
      rowCalls = calls;
      rowOther = otherThreadCalls;
   }
}
