package dev.aetheris.mc189.diag;

import com.sun.management.GarbageCollectorMXBean;
import com.sun.management.GcInfo;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.AetherisClient;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;

public final class SlowFrames {
   private static final long LIMIT_NS = limit();
   public static final boolean ON = LIMIT_NS > 0L;
   static final int SAMPLE = 64;
   private static final int HEAD = 0;
   private static final int TICK = 1;
   private static final int WAIT = 2;
   private static final int WORLD = 3;
   private static final int SCENE = 4;
   private static final int END = 5;
   private static final int HUD = 6;
   static final int PICK = 7;
   static final int VIEW = 8;
   static final int WALK = 9;
   static final int CHUNKS = 10;
   static final int TERRAIN = 11;
   static final int ENTITIES = 12;
   static final int TILES = 13;
   static final int PARTICLES = 14;
   static final int OTHER = 15;
   private static final String[] NAMES = new String[]{"pick", "view", "walk", "chunks", "terrain", "entities", "tiles", "particles", "other"};
   private static final long[] PART = new long[16];
   private static final String[] SECTIONS = new String[]{
      "center",
      "clear",
      "camera",
      "frustum",
      "culling",
      "sky",
      "prepareterrain",
      "terrain_setup",
      "camera",
      "renderlistcamera",
      "cull",
      "culling",
      "updatechunks",
      "terrain",
      "filterempty",
      "render_SOLID",
      "entities",
      "prepare",
      "global",
      "entities",
      "blockentities",
      "destroyProgress",
      "litParticles",
      "particles",
      "weather",
      "translucent",
      "translucent_sort",
      "filterempty",
      "render_TRANSLUCENT",
      "aboveClouds",
      "hand"
   };
   public static final boolean AB = ON && Boolean.getBoolean("aetheris.diag.slowFrames.ab");
   private static final int PATTERN = 150;
   private static final int TOLD_AFTER = 600;
   private static final long[] WORKER = new long[3];
   private static final long[] WORKER_WAS = new long[3];
   private static BufferedWriter out;
   private static List<GarbageCollectorMXBean> collectors;
   private static long[] collections;
   private static double cyclesPerNs;
   private static ArcRenderer renderer;
   private static long frameStart;
   private static long partStart;
   private static boolean headDone;
   private static int ticks;
   private static long frames;
   private static long cyclesWas = -1L;
   private static final StringBuilder LINES = new StringBuilder(16384);
   private static boolean acting = true;
   private static boolean wanted = !AB;
   private static int row;
   private static Object worldProfiler;
   private static int worldPart;
   private static long worldStart;
   private static long worldMark;
   private static long worldCycles;
   private static long hudCycles;
   private static final long[] TOLD = new long[PART.length];
   private static int worlds;
   private static int timed;

   private SlowFrames() {
   }

   private static long limit() {
      try {
         return (long)(Double.parseDouble(System.getProperty("aetheris.diag.slowFrames", "0")) * 1000000.0);
      } catch (NumberFormatException var1) {
         return 0L;
      }
   }

   public static void open(String fpsLog) {
      if (ON) {
         try {
            out = Files.newBufferedWriter(Paths.get(fpsLog + ".slow.csv"), StandardCharsets.UTF_8);
            out.write(
               "unix_ms,kind,frame,head,ticks,tick,wait,world,"
                  + String.join(",", NAMES)
                  + ",scene,hud,end,rest,ran,world_ran,hud_ran,gc,w_busy,w_ran,w_gpu,tick_parts\n"
            );
         } catch (IOException var3) {
            AetherisClient.LOGGER.error("[slowframes] cannot write", var3);
            return;
         }

         collectors = new ArrayList<>();

         for (java.lang.management.GarbageCollectorMXBean b : ManagementFactory.getGarbageCollectorMXBeans()) {
            if (b instanceof GarbageCollectorMXBean && !b.getName().contains("Cycles")) {
               collectors.add((GarbageCollectorMXBean)b);
            }
         }

         collections = new long[collectors.size()];
         cyclesPerNs = ThreadCycles.perNanosecond(5);
         AetherisClient.LOGGER
            .info(
               String.format(
                  Locale.ROOT,
                  "[slowframes] frames of %.1f ms and more, and every %dth, to %s.slow.csv (%.3f cycles per ns)",
                  LIMIT_NS / 1000000.0,
                  64,
                  fpsLog,
                  cyclesPerNs
               )
            );
      }
   }

   public static void renderer(ArcRenderer r) {
      if (renderer != r) {
         renderer = r;
         if (out != null && r != null) {
            AetherisClient.LOGGER.info(String.format(Locale.ROOT, "[slowframes] the readings of a frame take about %.2f us here", cost()));
         }
      }
   }

   private static double cost() {
      long[] clock = new long[3];
      Object profiler = new Object();
      boolean was = acting;
      acting = true;
      long t0 = 0L;
      int n = 4000;

      for (int i = 0; i < 2 * n; i++) {
         if (i == n) {
            t0 = System.nanoTime();
         }

         frameStart = System.nanoTime();
         headDone = false;
         ThreadCycles.now();
         renderer.workerClock(clock);
         waitStart();
         waitEnd();
         worldStart(profiler);

         for (String s : SECTIONS) {
            section(profiler, s);
         }

         worldEnd();
         hudStart();
         hudEnd();
         endStart();
         endEnd();
      }

      double us = (System.nanoTime() - t0) / 1000.0 / n;
      clear();
      frameStart = 0L;
      acting = was;
      return us;
   }

   private static void clear() {
      for (int i = 0; i < PART.length; i++) {
         PART[i] = 0L;
      }

      worldCycles = 0L;
      hudCycles = 0L;
      ticks = 0;
      headDone = false;
   }

   public static void loop() {
      if (out != null) {
         if (acting != wanted) {
            acting = wanted;
            clear();
            frameStart = 0L;
         }

         if (acting) {
            if (worlds < 600) {
               tell();
            }

            long now = System.nanoTime();
            long cycles = ThreadCycles.now();
            boolean worker = renderer != null && renderer.workerClock(WORKER);
            if (frameStart != 0L) {
               frames++;
               long d = now - frameStart;
               boolean slow = d >= LIMIT_NS;
               if (slow || frames % 64L == 0L) {
                  line(d, slow, cycles, worker);
                  now = System.nanoTime();
                  cycles = ThreadCycles.now();
               }
            }

            System.arraycopy(WORKER, 0, WORKER_WAS, 0, WORKER.length);
            cyclesWas = cycles;
            clear();
            frameStart = now;
         }
      }
   }

   private static void tell() {
      if (frameStart != 0L && Minecraft.m_20213497().f_26407825 != null) {
         if (PART[3] > 0L) {
            timed++;

            for (int i = 0; i < PART.length; i++) {
               TOLD[i] = TOLD[i] + PART[i];
            }
         }

         if (++worlds >= 600) {
            if (timed == 0) {
               AetherisClient.LOGGER.warn("[slowframes] NOT TIMED: no world drawing in {} frames with a world; do not use this log", worlds);
            } else {
               StringBuilder b = new StringBuilder();

               for (int i = 0; i < NAMES.length; i++) {
                  b.append(String.format(Locale.ROOT, " %s %.3f", NAMES[i], TOLD[7 + i] / 1000000.0 / timed));
               }

               AetherisClient.LOGGER
                  .info(
                     String.format(
                        Locale.ROOT,
                        "[slowframes] timed in %d of %d frames with a world, mean ms: world %.3f =%s; hud %.3f",
                        timed,
                        worlds,
                        TOLD[3] / 1000000.0 / timed,
                        b,
                        TOLD[6] / 1000000.0 / timed
                     )
                  );
            }
         }
      }
   }

   public static String finishRow() {
      String f = acting ? ",1" : ",0";
      row = (row + 1) % 8;
      wanted = (150 & 1 << row) != 0;
      return f;
   }

   private static long now() {
      long now = System.nanoTime();
      if (!headDone) {
         headDone = true;
         PART[0] = now - frameStart;
      }

      return now;
   }

   private static long cycles() {
      return ON ? ThreadCycles.now() : 0L;
   }

   private static void start() {
      if (acting) {
         partStart = now();
      }
   }

   private static void end(int part) {
      if (acting) {
         PART[part] = PART[part] + (System.nanoTime() - partStart);
      }
   }

   public static void tickStart() {
      start();
      ticks++;
   }

   public static void tickEnd() {
      end(1);
   }

   public static void waitStart() {
      start();
   }

   public static void waitEnd() {
      end(2);
   }

   public static void endStart() {
      start();
   }

   public static void endEnd() {
      end(5);
   }

   public static void hudStart() {
      if (acting) {
         partStart = now();
         hudCycles = hudCycles - cycles();
      }
   }

   public static void hudEnd() {
      if (acting) {
         hudCycles = hudCycles + cycles();
         PART[6] = PART[6] + (System.nanoTime() - partStart);
      }
   }

   public static void worldStart(Object profiler) {
      if (acting) {
         worldStart = now();
         worldMark = worldStart;
         worldPart = 7;
         worldProfiler = profiler;
         worldCycles = worldCycles - cycles();
      }
   }

   public static void worldEnd() {
      if (acting) {
         worldProfiler = null;
         worldCycles = worldCycles + cycles();
         long now = System.nanoTime();
         PART[worldPart] = PART[worldPart] + (now - worldMark);
         PART[3] = PART[3] + (now - worldStart);
      }
   }

   public static void section(Object profiler, String name) {
      if (profiler == worldProfiler) {
         int part = part(name);
         if (part >= 0 && part != worldPart && (worldPart != 9 || part == 10)) {
            long now = System.nanoTime();
            PART[worldPart] = PART[worldPart] + (now - worldMark);
            worldMark = now;
            worldPart = part;
         }
      }
   }

   static int part(String name) {
      switch (name) {
         case "center":
         case "clear":
         case "camera":
         case "frustum":
         case "culling":
         case "sky":
         case "prepareterrain":
            return 8;
         case "terrain_setup":
            return 9;
         case "updatechunks":
            return 10;
         case "terrain":
         case "translucent":
            return 11;
         case "entities":
            return 12;
         case "blockentities":
            return 13;
         case "litParticles":
         case "particles":
            return 14;
         case "outline":
         case "destroyProgress":
         case "weather":
         case "aboveClouds":
         case "hand":
            return 15;
         default:
            return -1;
      }
   }

   static int current() {
      return worldPart;
   }

   static long ns(int part) {
      return PART[part];
   }

   static long worldNs() {
      return PART[3];
   }

   public static void scene(long ns) {
      if (acting) {
         PART[4] = PART[4] + ns;
      }
   }

   private static void line(long d, boolean slow, long cycles, boolean worker) {
      long rest = d - PART[0] - PART[1] - PART[2] - PART[3] - PART[6] - PART[5];
      StringBuilder b = LINES;
      b.append(System.currentTimeMillis()).append(slow ? ",slow" : ",sample");
      ms(b, d);
      ms(b, PART[0]);
      b.append(',').append(ticks);
      ms(b, PART[1]);
      ms(b, PART[2]);
      ms(b, PART[3]);

      for (int i = 7; i <= 15; i++) {
         ms(b, PART[i]);
      }

      ms(b, PART[4]);
      ms(b, PART[6]);
      ms(b, PART[5]);
      ms(b, rest);
      boolean counted = cycles >= 0L && cyclesWas >= 0L && cyclesPerNs > 0.0;
      ms(b, counted ? (long)((cycles - cyclesWas) / cyclesPerNs) : -1L);
      ms(b, counted ? (long)(worldCycles / cyclesPerNs) : -1L);
      ms(b, counted ? (long)(hudCycles / cyclesPerNs) : -1L);
      ms(b, pauses(d));
      ms(b, worker ? WORKER[0] - WORKER_WAS[0] : -1L);
      ms(b, worker && cyclesPerNs > 0.0 ? (long)((WORKER[1] - WORKER_WAS[1]) / cyclesPerNs) : -1L);
      ms(b, worker ? WORKER[2] - WORKER_WAS[2] : -1L);
      b.append(',');
      if (TickCost.ON && ticks > 0) {
         TickCost.lastTick(b);
      }

      b.append('\n');
   }

   private static void ms(StringBuilder b, long ns) {
      long us = ns < 0L ? -1L : (ns + 500L) / 1000L;
      if (us < 0L) {
         b.append(",-1");
      } else {
         b.append(',').append(us / 1000L).append('.');
         long f = us % 1000L;
         b.append((char)(48L + f / 100L)).append((char)(48L + f / 10L % 10L)).append((char)(48L + f % 10L));
      }
   }

   private static long pauses(long d) {
      long sum = 0L;

      for (int i = 0; i < collections.length; i++) {
         GarbageCollectorMXBean c = collectors.get(i);
         long n = c.getCollectionCount();
         if (n != collections[i]) {
            collections[i] = n;
            GcInfo g = c.getLastGcInfo();
            if (g != null) {
               long end = ManagementFactory.getRuntimeMXBean().getUptime();
               long start = end - d / 1000000L - 1L;
               sum += Math.max(0L, Math.min(end, g.getEndTime()) - Math.max(start, g.getStartTime())) * 1000000L;
            }
         }
      }

      return sum;
   }

   public static void flush() {
      if (out != null && LINES.length() != 0) {
         try {
            out.append(LINES);
            out.flush();
         } catch (IOException var1) {
            out = null;
            AetherisClient.LOGGER.error("[slowframes] write failed, stopped", var1);
         }

         LINES.setLength(0);
      }
   }
}
