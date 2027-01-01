package dev.aetheris.mc189.bench;

import com.google.gson.JsonObject;
import com.sun.management.OperatingSystemMXBean;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcFrame;
import java.io.IOException;
import java.lang.management.BufferPoolMXBean;
import java.lang.management.ManagementFactory;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import javax.management.ObjectName;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_14917579;
import net.minecraft.unmapped.C_34399650;
import net.minecraft.unmapped.C_43496149;
import net.minecraft.unmapped.C_54810664;
import net.minecraft.unmapped.C_57778754;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_91543234;
import net.minecraft.unmapped.C_95462098;

public final class SoakRun {
   private static final String OUT = System.getProperty("aetheris.soak", "");
   private static final int EVERY = Math.max(1, Integer.getInteger("aetheris.soak.every", 3));
   private static final long SETTLE_NS = Integer.getInteger("aetheris.soak.settle", 5).intValue() * 1000000000L;
   private static final long SAMPLE_NS = Integer.getInteger("aetheris.soak.sample", 2).intValue() * 1000000000L;
   private static final long PASS_NS = 1500000000L;
   private static final long LENGTH_NS = Integer.getInteger("aetheris.soak.seconds", 420).intValue() * 1000000000L;
   private static final String WALK = System.getProperty("aetheris.soak.walk", "");
   private static final Class<?>[] WATCHED = new Class[]{
      C_34399650.class, C_57778754.class, C_54810664.class, C_14917579.class, C_68333747.class, C_66554568.class, Thread.class
   };
   private final Minecraft mc;
   private final Path out;
   private final long began = System.nanoTime();
   private final long[] intervals = new long[65536];
   private int samples;
   private boolean sampling;
   private long lastFrame;
   private int world;
   private int worlds;
   private int rows;
   private int dimension;
   private boolean row;
   private long since;
   private double x;
   private double z;
   private boolean done;
   private final SoakWalk wanted;
   private SoakWalk walk;

   private SoakRun(Minecraft mc, Path out) {
      this.mc = mc;
      this.out = out;
      this.wanted = WALK.isEmpty() ? null : new SoakWalk(mc, this, WALK, System.getProperty("aetheris.soak.spot", ""));
   }

   public static SoakRun createIfRequested(Minecraft mc) {
      if (OUT.isEmpty()) {
         return null;
      } else {
         SoakRun s = new SoakRun(mc, Paths.get(OUT));
         mc.f_58088711.f_35709851 = 260;
         mc.f_58088711.f_70387569 = false;
         mc.f_58088711.f_97289845 = Integer.getInteger("aetheris.soak.rd", 8);
         mc.f_58088711.f_30564865 = false;
         s.since = System.nanoTime();
         JsonObject o = s.event("start");
         o.addProperty("pid", ManagementFactory.getRuntimeMXBean().getName().split("@")[0]);
         o.addProperty("version", AetherisClient.VERSION);
         s.write(o);
         return s;
      }
   }

   public void onFrame(long now) {
      if (!this.done) {
         if (this.mc.f_26407825 != null && this.mc.f_28396371 != null) {
            int id = System.identityHashCode(this.mc.f_26407825);
            if (id != this.world) {
               this.world = id;
               this.dimension = this.mc.f_28396371.f_11819711;
               this.row = this.worlds % EVERY == 0;
               this.worlds++;
               this.arrived(now);
               if (this.walk != null) {
                  this.row = false;
                  this.walk.joined(now);
               }

               JsonObject o = this.event("world");
               o.addProperty("row", this.row);
               this.write(o);
            } else if (this.walk != null) {
               if (this.walk.onFrame(now)) {
                  this.done = true;
                  this.mc.m_12353564();
               }
            } else if (this.since != 0L) {
               double dx = this.mc.f_28396371.f_78826675 - this.x;
               double dz = this.mc.f_28396371.f_97691941 - this.z;
               if (dx * dx + dz * dz > 1024.0) {
                  this.arrived(now);
               } else {
                  if (!this.row) {
                     if (now - this.since > 1500000000L) {
                        this.since = 0L;
                        this.write(this.event("passed"));
                     }
                  } else if (!this.sampling) {
                     if (now - this.since > SETTLE_NS) {
                        this.sampling = true;
                        this.samples = 0;
                        this.lastFrame = 0L;
                     }
                  } else if (now - this.since > SETTLE_NS + SAMPLE_NS) {
                     this.sampling = false;
                     this.since = 0L;
                     this.measure(now);
                  }
               }
            }
         } else {
            this.sampling = false;
            if (this.world == 0 && !(this.mc.f_70816363 instanceof C_43496149)) {
               if (now - this.since > 2000000000L) {
                  this.since = now;
                  this.mc.m_52715402(new C_43496149(new C_95462098(), this.mc, new C_91543234("soak", System.getProperty("aetheris.soak.server"), false)));
               }
            } else {
               this.world = 0;
               this.since = now;
            }
         }
      }
   }

   private void arrived(long now) {
      this.x = this.mc.f_28396371.f_78826675;
      this.z = this.mc.f_28396371.f_97691941;
      this.since = now;
      this.sampling = false;
   }

   public void onRenderedFrame(long nanos) {
      if (this.walk != null) {
         this.walk.onRenderedFrame(nanos);
      } else if (this.sampling) {
         if (this.lastFrame != 0L && this.samples < this.intervals.length) {
            this.intervals[this.samples++] = nanos - this.lastFrame;
         }

         this.lastFrame = nanos;
      }
   }

   private void measure(long now) {
      boolean over = now - this.began > LENGTH_NS;
      boolean last = over && this.wanted == null;
      if (over && this.dimension == 0) {
         this.walk = this.wanted;
      }

      JsonObject o = this.event("row");
      o.addProperty("n", this.rows);
      long[] sorted = Arrays.copyOf(this.intervals, this.samples);
      Arrays.sort(sorted);
      o.addProperty("frames", this.samples);
      if (this.samples > 0) {
         o.addProperty("frame_us", Arrays.stream(sorted).average().orElse(0.0) / 1000.0);
         o.addProperty("p50_us", sorted[this.samples / 2] / 1000.0);
         o.addProperty("p99_us", sorted[(int)(this.samples * 0.99)] / 1000.0);
      }

      ArcStats s = ArcFrame.traceStats();
      if (s != null) {
         o.addProperty("arena_used", s.arenaUsedBytes);
         o.addProperty("arena_capacity", s.arenaCapacityBytes);
         o.addProperty("meshes", s.meshesLive);
         o.addProperty("models", s.modelsLive);
         o.addProperty("model_bytes", s.modelBytes);
      }

      o.addProperty("groups", ArcFrame.groups());
      o.addProperty("players", this.mc.f_26407825.f_51003174.size());
      String histogram = liveObjects();
      parse(histogram, o);

      for (BufferPoolMXBean b : ManagementFactory.getPlatformMXBeans(BufferPoolMXBean.class)) {
         if (b.getName().equals("direct")) {
            o.addProperty("direct", b.getMemoryUsed());
            o.addProperty("direct_buffers", b.getCount());
         }
      }

      o.addProperty("committed", ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class).getCommittedVirtualMemorySize());
      o.addProperty("java_threads", ManagementFactory.getThreadMXBean().getThreadCount());
      o.addProperty("last", last);
      o.addProperty("walk", this.walk != null);
      if (this.rows % 10 == 0 || last || this.walk != null) {
         save(Paths.get(this.out + "." + this.rows + ".txt"), histogram, false);
      }

      this.rows++;
      this.write(o);
      if (last) {
         this.done = true;
         this.mc.m_12353564();
      }
   }

   private static String liveObjects() {
      try {
         return (String)ManagementFactory.getPlatformMBeanServer()
            .invoke(
               new ObjectName("com.sun.management:type=DiagnosticCommand"),
               "gcClassHistogram",
               new Object[]{new String[0]},
               new String[]{String[].class.getName()}
            );
      } catch (Exception var1) {
         AetherisClient.LOGGER.error("[soak] no class histogram", var1);
         return "";
      }
   }

   static void parse(String histogram, JsonObject o) {
      for (Class<?> c : WATCHED) {
         o.addProperty(c.getSimpleName(), 0);
      }

      for (String line : histogram.split("\n")) {
         String[] f = line.trim().split("\\s+");
         if (f.length >= 3 && f[0].equals("Total")) {
            o.addProperty("heap", Long.parseLong(f[2]));
         } else if (f.length >= 4 && f[0].endsWith(":")) {
            for (Class<?> c : WATCHED) {
               if (f[3].equals(c.getName())) {
                  o.addProperty(c.getSimpleName(), Long.parseLong(f[1]));
               }
            }
         }
      }
   }

   JsonObject event(String kind) {
      JsonObject o = new JsonObject();
      o.addProperty("event", kind);
      o.addProperty("ms", (System.nanoTime() - this.began) / 1000000L);
      o.addProperty("worlds", this.worlds);
      o.addProperty("dimension", this.dimension);
      return o;
   }

   void write(JsonObject o) {
      save(this.out, o + "\n", true);
   }

   private static void save(Path file, String text, boolean append) {
      try {
         Files.write(
            file,
            text.getBytes(StandardCharsets.UTF_8),
            StandardOpenOption.CREATE,
            StandardOpenOption.WRITE,
            append ? StandardOpenOption.APPEND : StandardOpenOption.TRUNCATE_EXISTING
         );
      } catch (IOException var4) {
         AetherisClient.LOGGER.error("[soak] cannot write {}", file, var4);
      }
   }

   static {
      if (!OUT.isEmpty() && System.getProperty("aetheris.soak.server", "").isEmpty()) {
         throw new IllegalArgumentException("aetheris.soak needs aetheris.soak.server=<host:port>");
      }
   }
}
