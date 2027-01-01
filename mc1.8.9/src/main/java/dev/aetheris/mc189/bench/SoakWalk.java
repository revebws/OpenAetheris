package dev.aetheris.mc189.bench;

import com.google.gson.JsonObject;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.mc189.arc.ArcFrame;
import java.util.Arrays;
import net.minecraft.client.Minecraft;

final class SoakWalk {
   private static final int VIEWS = 2;
   private static final int SLICES = 8;
   private static final int PAGES_IN = 150;
   private static final long WARM_NS = 150000000L;
   private static final long SLICE_NS = 1000000000L;
   private static final long QUIET_NS = 500000000L;
   private static final long LEAST_NS = 3000000000L;
   private static final long LONGEST_NS = 45000000000L;
   private static final long WALK_ROW_NS = 2000000000L;
   private static final double HIGH = 115.0;
   private final Minecraft mc;
   private final SoakRun run;
   private final int[] distances;
   private final double spotX;
   private final double spotZ;
   private SoakWalk.State state = SoakWalk.State.SETTLE;
   private long since;
   private int leg = -1;
   private int view;
   private boolean walked;
   private boolean left;
   private long quietAt;
   private long commits;
   private int quiet;
   private int slice;
   private SoakWalk.Arm pages;
   private SoakWalk.Arm order;
   private ArcStats from;
   private long lastFrame;

   SoakWalk(Minecraft mc, SoakRun run, String distances, String spot) {
      this.mc = mc;
      this.run = run;
      this.distances = Arrays.stream(distances.split(",")).mapToInt(s -> Integer.parseInt(s.trim())).toArray();
      String[] at = spot.split(",");
      if (at.length != 2) {
         throw new IllegalArgumentException("aetheris.soak.spot=<x,z>: " + spot);
      } else {
         this.spotX = Double.parseDouble(at[0]);
         this.spotZ = Double.parseDouble(at[1]);
      }
   }

   void joined(long now) {
      if (this.leg < 0) {
         this.nextLeg(now);
      }

      this.settle(now);
   }

   private void nextLeg(long now) {
      this.leg++;
      this.view = 0;
      this.walked = false;
      if (this.leg < this.distances.length) {
         this.mc.f_58088711.f_97289845 = this.distances[this.leg];
      }

      this.settle(now);
   }

   private void settle(long now) {
      this.state = SoakWalk.State.SETTLE;
      this.since = now;
      this.quietAt = now;
      this.quiet = 0;
   }

   boolean onFrame(long now) {
      switch (this.state) {
         case SETTLE:
            if (!this.atSpot(this.view)) {
               this.settle(now);
            } else if (now - this.quietAt >= 500000000L) {
               ArcStats sx = ArcFrame.traceStats();
               this.quiet = sx != null && sx.meshCommits - this.commits <= 3L ? this.quiet + 1 : 0;
               this.commits = sx == null ? 0L : sx.meshCommits;
               this.quietAt = now;
               if (this.quiet >= 3 && now - this.since >= 3000000000L || now - this.since >= 45000000000L) {
                  this.slice = 0;
                  this.pages = new SoakWalk.Arm();
                  this.order = new SoakWalk.Arm();
                  this.warm(now);
               }
            }

            return false;
         case WARM:
            if (now - this.since >= 150000000L) {
               this.from = ArcFrame.traceStats();
               this.lastFrame = 0L;
               this.since = now;
               this.state = SoakWalk.State.SLICE;
            }

            return false;
         case SLICE:
            if (now - this.since < 1000000000L) {
               return false;
            } else {
               ArcStats s = ArcFrame.traceStats();
               if (this.from != null && s != null) {
                  this.arm().add(this.from, s);
               }

               if (++this.slice < 8) {
                  this.warm(now);
                  return false;
               }

               return this.measured(now, s);
            }
         default:
            this.away(now);
            return false;
      }
   }

   private void warm(long now) {
      ArcFrame.terrainByPage(this.arm() == this.pages);
      this.since = now;
      this.state = SoakWalk.State.WARM;
   }

   private SoakWalk.Arm arm() {
      return (150 >> this.slice & 1) != 0 ? this.pages : this.order;
   }

   private boolean measured(long now, ArcStats s) {
      ArcFrame.terrainByPage(true);
      boolean lastView = this.view == 1;
      boolean last = lastView && this.walked && this.leg == this.distances.length - 1;
      JsonObject o = this.run.event("spot");
      o.addProperty("rd", this.distances[this.leg]);
      o.addProperty("high", this.view == 0);
      o.addProperty("walked", this.walked);
      o.addProperty("quiet", this.quiet >= 3);
      gauges(o, s);
      this.pages.write(o, "pages");
      this.order.write(o, "order");
      o.addProperty("walk", lastView && !this.walked);
      o.addProperty("last", last);
      this.run.write(o);
      if (!lastView) {
         this.view++;
         this.settle(now);
      } else if (!this.walked) {
         this.state = SoakWalk.State.AWAY;
         this.left = false;
         this.from = ArcFrame.traceStats();
         this.since = now;
      } else if (!last) {
         this.nextLeg(now);
      }

      return last;
   }

   private void away(long now) {
      if (this.left && this.atSpot(0)) {
         this.walked = true;
         this.view = 0;
         this.settle(now);
      } else {
         this.left = this.left | Math.abs(this.mc.f_28396371.f_78826675 - this.spotX) + Math.abs(this.mc.f_28396371.f_97691941 - this.spotZ) > 16.0;
         if (now - this.since >= 2000000000L) {
            ArcStats s = ArcFrame.traceStats();
            JsonObject o = this.run.event("walk");
            o.addProperty("rd", this.distances[this.leg]);
            o.addProperty("x", this.mc.f_28396371.f_78826675);
            if (this.from != null && s != null) {
               SoakWalk.Arm a = new SoakWalk.Arm();
               a.add(this.from, s);
               a.write(o, "pages");
            }

            gauges(o, s);
            this.run.write(o);
            this.from = s;
            this.since = now;
         }
      }
   }

   private static void gauges(JsonObject o, ArcStats s) {
      if (s != null) {
         o.addProperty("arena_used", s.arenaUsedBytes);
         o.addProperty("arena_capacity", s.arenaCapacityBytes);
         o.addProperty("meshes", s.meshesLive);
      }
   }

   private boolean atSpot(int view) {
      return at(this.mc.f_28396371.f_78826675, this.mc.f_28396371.f_31030949, this.mc.f_28396371.f_97691941, this.spotX, this.spotZ, view);
   }

   static boolean at(double x, double y, double z, double spotX, double spotZ, int view) {
      return Math.abs(x - spotX) < 1.0 && Math.abs(z - spotZ) < 1.0 && y > 115.0 == (view == 0);
   }

   void onRenderedFrame(long nanos) {
      if (this.state == SoakWalk.State.SLICE) {
         if (this.lastFrame != 0L) {
            this.arm().frame(nanos - this.lastFrame);
         }

         this.lastFrame = nanos;
      }
   }

   static final class Arm {
      private final long[] intervals = new long[32768];
      private int samples;
      private long frames;
      private long calls;
      private long gpuFrames;
      private long gpuNs;
      private long terrainNs;

      void add(ArcStats from, ArcStats to) {
         this.frames = this.frames + (to.frames - from.frames);
         this.calls = this.calls + (to.terrainCalls - from.terrainCalls);
         this.gpuFrames = this.gpuFrames + (to.gpuFrames - from.gpuFrames);
         this.gpuNs = this.gpuNs + (to.gpuFrameNs - from.gpuFrameNs);
         this.terrainNs = this.terrainNs + (to.terrainGpuNs - from.terrainGpuNs);
      }

      void frame(long ns) {
         if (this.samples < this.intervals.length) {
            this.intervals[this.samples++] = ns;
         }
      }

      void write(JsonObject o, String name) {
         o.addProperty(name + "_frames", this.frames);
         if (this.frames > 0L) {
            o.addProperty(name + "_calls", (double)this.calls / this.frames);
         }

         if (this.gpuFrames > 0L) {
            o.addProperty(name + "_gpu_us", this.gpuNs / 1000.0 / this.gpuFrames);
            o.addProperty(name + "_terrain_gpu_us", this.terrainNs / 1000.0 / this.gpuFrames);
         }

         if (this.samples > 0) {
            long[] s = Arrays.copyOf(this.intervals, this.samples);
            Arrays.sort(s);
            o.addProperty(name + "_us", Arrays.stream(s).average().orElse(0.0) / 1000.0);
            o.addProperty(name + "_p50_us", s[this.samples / 2] / 1000.0);
            o.addProperty(name + "_p99_us", s[(int)(this.samples * 0.99)] / 1000.0);
         }
      }
   }

   private static enum State {
      SETTLE,
      WARM,
      SLICE,
      AWAY;
   }
}
