package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcCompat;
import dev.aetheris.arc.api.ArcOptions;
import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.arc.api.ArcStats;
import dev.aetheris.arc.api.PresentCadence;
import dev.aetheris.bench.BenchReport;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.diag.FrameProf;
import dev.aetheris.mc189.diag.FrameTrace;
import dev.aetheris.mc189.diag.GpuProf;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.PerfConfig;
import java.lang.reflect.InvocationTargetException;
import java.nio.file.Path;
import net.minecraft.client.Minecraft;

public final class ArcBridge {
   private static final boolean TIMING = System.getProperty("aetheris.bench") != null;
   private static ArcRenderer arc;
   private static ArcHud hud;
   private static long javaNs;
   private static long javaFrames;
   private static long beginNanos;

   private ArcBridge() {
   }

   public static void init(Minecraft mc) {
      if (arc == null && Opt.arcRequested()) {
         int feature = Runtime.version().feature();
         if (feature < 22) {
            AetherisClient.LOGGER.info("[arc] Java {} has no FFM (needs 22+): ARC off, rendering the vanilla way", feature);
         } else {
            ArcOptions o = new ArcOptions();
            o.gpuTimers = PerfConfig.bool("aetheris.arc.timers", TIMING);
            o.forceGl33 = PerfConfig.bool("aetheris.arc.gl33", false);
            o.debugLabels = PerfConfig.bool("aetheris.arc.debug", false);
            o.noQueryBuffer = !PerfConfig.bool("aetheris.arc.qbo", true);
            o.terrain = Opt.arcTerrainRequested();
            o.entity = o.terrain && Opt.arcEntityRequested();
            o.noIndirect = !PerfConfig.bool("aetheris.arc.indirect", true);
            o.terrainPageMib = PerfConfig.integer("aetheris.arc.pagemib", 0);
            o.framesInFlight = PerfConfig.integer("aetheris.arc.slots", 4);
            o.compat = Opt.compatRequested();
            String dll = System.getProperty("aetheris.arc.dll");
            if (dll != null && !dll.isEmpty()) {
               o.dllOverride = Path.of(dll);
            }

            o.info = s -> AetherisClient.LOGGER.info(s);
            o.warn = s -> AetherisClient.LOGGER.warn(s);

            ArcRenderer r;
            try {
               Class<?> factory = Class.forName("dev.aetheris.arc.ArcFactory", true, ArcBridge.class.getClassLoader());
               r = (ArcRenderer)factory.getMethod("create", ArcOptions.class).invoke(null, o);
            } catch (InvocationTargetException var8) {
               AetherisClient.LOGGER.warn("[arc] unavailable ({}): rendering the vanilla way", String.valueOf(var8.getCause()));
               return;
            } catch (Throwable var9) {
               AetherisClient.LOGGER.warn("[arc] unavailable ({}): rendering the vanilla way", var9.toString());
               return;
            }

            AetherisClient.LOGGER.info("[arc] {}", r.describe());
            if (Opt.arcHudRequested()) {
               try {
                  hud = new ArcHud(mc, r);
               } catch (RuntimeException var7) {
                  AetherisClient.LOGGER.warn("[arc] HUD path unavailable ({}): HUD renders the vanilla way", var7.toString());
               }
            }

            if (o.terrain) {
               ArcTerrainBridge.start(mc, r);
            }

            if (o.entity && ArcTerrainBridge.active()) {
               ArcEntityBridge.start(mc, r);
            }

            boolean compat = false;
            if (o.compat) {
               ArcCompat c = r.compat();
               if (c != null) {
                  CompatRecorder.start(c);
                  compat = true;
               } else {
                  AetherisClient.LOGGER.warn("[arc] compat pass unavailable on this backend: drawing the vanilla way");
               }
            }

            if (hud == null && !ArcTerrainBridge.active() && !compat) {
               r.shutdown();
            } else {
               arc = r;
               if (PerfConfig.bool("aetheris.arc.vkprobe", false)) {
                  AetherisClient.LOGGER.info("[arc] Vulkan on the LWJGL 2 window: {}", r.probeVulkanOnGameWindow());
               }
            }
         }
      }
   }

   public static PresentCadence monitor(int fallback) {
      return arc != null && D3d11Probe.gameHwnd() != 0L ? new PresentCadence(arc::windowRefreshHz, D3d11Probe.gameHwnd(), fallback, null) : null;
   }

   public static boolean monitorChanged(PresentCadence cadence) {
      return cadence.poll(D3d11Probe.gameHwnd());
   }

   public static boolean hudActive() {
      ArcRenderer a = arc;
      return hud != null && a != null && a.inFrame() && !a.failed();
   }

   public static ArcHud hud() {
      return hud;
   }

   public static void beginFrame() {
      ArcRenderer a = arc;
      if (a != null) {
         if (a.failed()) {
            ArcTerrainBridge.onArcFailed();
            ArcEntityBridge.onArcFailed();
            if (CompatRecorder.ON) {
               CompatRecorder.stop();
            }
         } else {
            if (FrameProf.ON) {
               FrameProf.start("arc.beginFrame");
            }

            if (GpuProf.ON) {
               GpuProf.beforeFrame(a, Minecraft.m_20213497().f_40149437);
            }

            long t0 = System.nanoTime();
            a.beginFrame();
            long d = System.nanoTime() - t0;
            beginNanos = d;
            if (TIMING) {
               javaNs += d;
            }

            if (FrameTrace.ON) {
               FrameTrace.beginFrame(d);
            }

            if (GpuProf.ON) {
               GpuProf.frameStart();
            }

            if (FrameProf.ON) {
               FrameProf.end();
            }
         }
      }
   }

   public static void endFrame() {
      ArcRenderer a = arc;
      if (a != null && a.inFrame()) {
         if (TIMING) {
            long t0 = System.nanoTime();
            a.endFrame();
            javaNs = javaNs + (System.nanoTime() - t0);
            javaFrames++;
         } else {
            a.endFrame();
         }
      }
   }

   static void addJavaNs(long ns) {
      javaNs += ns;
   }

   static boolean timing() {
      return TIMING;
   }

   public static void shutdown() {
      ArcRenderer a = arc;
      arc = null;
      if (CompatRecorder.ON) {
         CompatRecorder.stop();
      }

      ArcEntityBridge.stop();
      ArcTerrainBridge.stop();
      if (a != null) {
         a.shutdown();
      }
   }

   public static long framesCompleted() {
      ArcRenderer a = arc;
      return a != null && !a.failed() ? a.framesCompleted() : -1L;
   }

   public static long lastBeginNanos() {
      return arc == null ? 0L : beginNanos;
   }

   public static long framesEnded() {
      ArcRenderer a = arc;
      return a != null && !a.failed() ? a.framesEnded() : -1L;
   }

   public static ArcStats statsOrNull() {
      ArcRenderer a = arc;
      return a != null && !a.failed() ? a.stats() : null;
   }

   public static void resetStats() {
      javaNs = 0L;
      javaFrames = 0L;
      if (arc != null) {
         arc.resetStats();
      }

      if (hud != null) {
         hud.resetFallbacks();
      }

      ArcTerrainBridge.resetStats();
      ArcEntityBridge.resetStats();
   }

   public static void fillReport(BenchReport report) {
      ArcRenderer a = arc;
      if (a == null) {
         report.arcBackend = Opt.arcRequested() ? "unavailable" : null;
      } else {
         ArcStats s = a.stats();
         report.arcBackend = a.failed() ? a.backendId() + " (failed)" : a.backendId();
         report.arcDescription = a.describe();
         long frames = Math.max(1L, s.frames);
         report.arcFrames = s.frames;
         report.arcCpuUsPerFrame = javaNs / 1000.0 / Math.max(1L, javaFrames);
         report.arcNativeCpuUsPerFrame = s.nativeCpuNs / 1000.0 / frames;
         report.arcGpuFrames = s.gpuFrames;
         report.arcGpuMissed = s.gpuMissed;
         report.arcGpuPassUsPerFrame = s.gpuFrames > 0L ? s.gpuPassNs / 1000.0 / s.gpuFrames : -1.0;
         report.arcGpuFrameUsPerFrame = s.gpuFrames > 0L ? s.gpuFrameNs / 1000.0 / s.gpuFrames : -1.0;
         report.arcRingWaits = s.ringWaits;
         report.arcDraws = s.draws;
         report.arcQuads = s.quads;
         report.arcDroppedQuads = s.droppedQuads;
         report.arcHudFallbacks = hud != null ? hud.fallbacks() : 0L;
         report.arcNativeBreakdownUs = new double[]{
            s.cpuAcquireNs / 1000.0 / frames,
            s.cpuCollectNs / 1000.0 / frames,
            s.cpuBeginNs / 1000.0 / frames,
            s.cpuSubmitNs / 1000.0 / frames,
            s.cpuEndNs / 1000.0 / frames
         };
         ArcTerrainBridge.fillReport(report, s, frames);
         ArcEntityBridge.fillReport(report, s, frames);
      }
   }
}
