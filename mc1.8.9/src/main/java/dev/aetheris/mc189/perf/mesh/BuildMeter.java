package dev.aetheris.mc189.perf.mesh;

import com.google.gson.JsonObject;
import dev.aetheris.arc.api.ArcMesher;
import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;
import java.nio.file.Path;
import java.util.concurrent.atomic.LongAdder;
import net.minecraft.unmapped.C_77523700;
import net.minecraft.unmapped.C_78125257;

public final class BuildMeter {
   public static final int EMPTY = 0;
   public static final int JAVA = 1;
   public static final int NATIVE = 2;
   private static final String[] NAMES = new String[]{"empty", "java", "native"};
   private static final LongAdder[] BUILDS = adders();
   private static final LongAdder[] WALL = adders();
   private static final LongAdder[] CYCLES = adders();
   private static final ThreadLocal<long[]> T = ThreadLocal.withInitial(() -> new long[4]);
   private static volatile ArcMesher counter;
   private static long tsc0;
   private static long ns0;

   private BuildMeter() {
   }

   private static LongAdder[] adders() {
      return new LongAdder[]{new LongAdder(), new LongAdder(), new LongAdder()};
   }

   public static synchronized void init() {
      if (counter == null && Runtime.version().feature() >= 22) {
         String dll = System.getProperty("aetheris.arc.dll");

         try {
            Class<?> f = Class.forName("dev.aetheris.arc.ArcMesherFactory", true, BuildMeter.class.getClassLoader());
            ArcMesher m = (ArcMesher)f.getMethod("open", Path.class).invoke(null, dll != null && !dll.isEmpty() ? Path.of(dll) : null);
            ns0 = System.nanoTime();
            tsc0 = m.tsc();
            counter = m;
         } catch (Throwable var3) {
            counter = null;
         }
      }
   }

   private static long cycles() {
      ArcMesher m = counter;
      return m == null ? 0L : m.threadCycles();
   }

   public static void start() {
      long[] t = T.get();
      t[0] = 0L;
      t[1] = System.nanoTime();
      t[2] = cycles();
      t[3] = 1L;
   }

   static void markNative() {
      T.get()[0] = 1L;
   }

   public static void end(C_78125257 compiled) {
      long[] t = T.get();
      if (t[3] != 0L) {
         t[3] = 0L;
         long wall = System.nanoTime() - t[1];
         long c = cycles() - t[2];
         boolean drawn = false;
         if (compiled != null) {
            for (C_77523700 layer : C_77523700.values()) {
               if (compiled.m_52089444(layer)) {
                  drawn = true;
                  break;
               }
            }
         }

         int kind = !drawn ? 0 : (t[0] != 0L ? 2 : 1);
         BUILDS[kind].increment();
         WALL[kind].add(wall);
         CYCLES[kind].add(c);
      }
   }

   public static long[] snapshot() {
      long[] s = new long[10];

      for (int k = 0; k < 3; k++) {
         s[k * 3] = BUILDS[k].sum();
         s[k * 3 + 1] = WALL[k].sum();
         s[k * 3 + 2] = CYCLES[k].sum();
      }

      s[9] = builderThreadsCpu();
      return s;
   }

   private static long builderThreadsCpu() {
      ThreadMXBean bean = ManagementFactory.getThreadMXBean();
      long sum = 0L;

      for (Thread t : Thread.getAllStackTraces().keySet()) {
         if (t.getName().startsWith("Chunk Batcher")) {
            long ns = bean.getThreadCpuTime(t.threadId());
            if (ns > 0L) {
               sum += ns;
            }
         }
      }

      return sum;
   }

   public static JsonObject json(long[] from) {
      long[] now = snapshot();
      double hz = cycleHz();
      JsonObject o = new JsonObject();

      for (int k = 0; k < 3; k++) {
         long builds = now[k * 3] - from[k * 3];
         long wall = now[k * 3 + 1] - from[k * 3 + 1];
         long cyc = now[k * 3 + 2] - from[k * 3 + 2];
         JsonObject g = new JsonObject();
         g.addProperty("builds", builds);
         g.addProperty("wall_s", wall / 1.0E9);
         g.addProperty("cpu_s", hz > 0.0 ? cyc / hz : 0.0);
         g.addProperty("wall_us_per_build", builds == 0L ? 0.0 : wall / 1000.0 / builds);
         g.addProperty("cpu_us_per_build", builds != 0L && !(hz <= 0.0) ? cyc / hz * 1000000.0 / builds : 0.0);
         o.add(NAMES[k], g);
      }

      o.addProperty("build_threads_cpu_s", (now[9] - from[9]) / 1.0E9);
      o.addProperty("cycle_hz", hz);
      o.addProperty("nativemesh", NativeMesh.ON);
      if (NativeMesh.ON) {
         o.addProperty("nativemesh_summary", NativeMesh.summary());
      }

      return o;
   }

   private static double cycleHz() {
      ArcMesher m = counter;
      if (m == null) {
         return 0.0;
      } else {
         long dt = System.nanoTime() - ns0;
         long dc = m.tsc() - tsc0;
         return dt <= 0L ? 0.0 : dc * 1.0E9 / dt;
      }
   }
}
