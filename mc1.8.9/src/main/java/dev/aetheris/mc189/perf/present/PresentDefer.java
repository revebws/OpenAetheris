package dev.aetheris.mc189.perf.present;

import dev.aetheris.arc.api.PresentCadence;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.ArcBridge;
import dev.aetheris.mc189.arc.RendererStatus;
import dev.aetheris.mc189.diag.FrameProf;
import dev.aetheris.mc189.diag.FrameTrace;
import dev.aetheris.mc189.diag.GpuProf;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import dev.aetheris.mc189.perf.PerfConfig;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_82837181;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL33;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.GLSync;

public final class PresentDefer {
   private static final double PER_REFRESH = PerfConfig.number("aetheris.presentdefer.perrefresh", 4.0);
   private static final double FIXED_HZ = PerfConfig.number("aetheris.presentdefer.hz", 0.0);
   private static final double MAX_HZ = PerfConfig.number("aetheris.presentdefer.maxhz", 500.0);
   private static final double MIN_PER_REFRESH = 2.0;
   private static final double FENCE_US = PerfConfig.number("aetheris.presentdefer.fenceus", 1000.0);
   private static final int AHEAD = Math.max(1, Math.min(8, PerfConfig.integer("aetheris.presentdefer.ahead", 3)));
   private static final String FLUSH = System.getProperty("aetheris.presentdefer.flush", "frame");
   private static final boolean GPU_TIME_WANTED = PerfConfig.bool("aetheris.presentdefer.gputime", false);
   private static final String SWEEP = System.getProperty("aetheris.presentdefer.sweep");
   private static final boolean PROFILE = PerfConfig.bool("aetheris.presentdefer.profile", false);
   private static final boolean ARC_MARKERS = PerfConfig.bool("aetheris.presentdefer.arcmarkers", true);
   private static final int FRAME_RING = 8192;
   private static final int FRAME_MASK = 8191;
   private static final int MAX_GROUP = 8192 / (AHEAD + 2);
   private static final long[] frameEnd = new long[8192];
   private static final long[] frameArc = new long[8192];
   private static boolean markerMode;
   private static long markerFrames;
   private static boolean gpuBound;
   private static final long BUSY_WINDOW_NANOS = 250000000L;
   private static final int BUSY_PERCENT = Math.max(1, PerfConfig.integer("aetheris.presentdefer.busypct", 10));
   private static final int BUSY_WINDOWS = 2;
   private static final long RING_WAIT_NANOS = 10000L;
   private static long busyWindowStart;
   private static long busyWaitNanos;
   private static int busyWindowsInRow;
   private static long confirmationSwitches;
   private static long lastFenceWaitNanos;
   private static final long CALM_NANOS = 2000000000L;
   private static final int FENCE_RING = AHEAD + 1;
   private static final GLSync[] fences = new GLSync[FENCE_RING];
   private static final long[] fenceEnd = new long[FENCE_RING];
   private static final int[] queries = new int[FENCE_RING];
   private static int fTail;
   private static int fInFlight;
   private static long fencedUpTo;
   private static long lastFenceNanos;
   private static final boolean PACE = PerfConfig.bool("aetheris.presentdefer.pace", true);
   private static long frameAvgNanos;
   private static long lastUpdateNanos;
   private static final boolean TICK_AWARE = PerfConfig.bool("aetheris.presentdefer.tickaware", true);
   private static final long TICK_POSTPONE_MAX_NANOS = 2500000L;
   private static final long TICK_SLACK_NANOS = 1250000L;
   private static long frameStartNanos;
   private static long postponed;
   private static boolean postponing;
   private static boolean pacing;
   private static final int CALM_RETIRES = 64;
   private static int calmRetires = 64;
   private static final int UNINITIALISED = 0;
   private static final int READY = 1;
   private static final int UNAVAILABLE = -1;
   private static int state = 0;
   private static boolean gpuTime;
   private static boolean loopCall;
   private static Minecraft mc;
   private static double refreshHz;
   private static PresentCadence monitor;
   private static long lastMonitorPoll;
   private static long intervalNanos;
   private static long fenceNanos;
   private static final int FLUSH_NONE = 0;
   private static final int FLUSH_FENCE = 1;
   private static final int FLUSH_FRAME = 2;
   private static int flushMode;
   private static String policy = "?";
   private static long nextPresentNanos;
   private static String[] sweepSteps;
   private static long sweepStepNanos;
   private static int sweepIndex = -1;
   private static long sweepStepStart;
   private static long submitted;
   private static long completed;
   private static long fenceCount;
   private static long presents;
   private static long deferred;
   private static long swapNanos;
   private static long waitNanos;
   private static long profFence;
   private static long profPoll;
   private static long profDelete;
   private static long profFlush;
   private static long profMessages;
   private static long profFences;
   private static long profDeferred;
   private static long profFrames;
   private static long f3Completed;
   private static long f3Presents;
   private static int lastRendered = -1;
   private static int lastPresents = -1;
   private static int lastLoopFrames = -1;
   private static String debugLine;
   private static int debugLineRendered = Integer.MIN_VALUE;
   private static int debugLinePresents = Integer.MIN_VALUE;
   private static int early = -1;
   private static long blitSkipped;
   public static boolean blitSkipAbOff;

   private PresentDefer() {
   }

   public static boolean decideFrame() {
      early = -1;
      if (state == 1 && intervalNanos >= 0L && sweepSteps == null) {
         boolean due = presentDue(System.nanoTime());
         early = due ? 1 : 0;
         return due;
      } else {
         return true;
      }
   }

   public static boolean frameDeferred() {
      return early == 0;
   }

   public static void countBlitSkip() {
      blitSkipped++;
   }

   public static long blitSkipped() {
      return blitSkipped;
   }

   public static void markLoopFrame() {
      loopCall = true;
   }

   public static void update(Minecraft minecraft) {
      boolean loop = loopCall;
      loopCall = false;
      if (state == 0) {
         init(minecraft);
      }

      if (loop && state == 1) {
         long now = System.nanoTime();
         if (lastUpdateNanos != 0L) {
            long dt = Math.min(now - lastUpdateNanos, 5000000L);
            frameAvgNanos = frameAvgNanos + (dt - frameAvgNanos >> 5);
         }

         lastUpdateNanos = now;
         if (monitor != null && now - lastMonitorPoll >= 1000000000L) {
            lastMonitorPoll = now;
            if (ArcBridge.monitorChanged(monitor)) {
               refreshHz = monitor.refreshHz();
               setPolicy(Double.toString(PER_REFRESH));
            }
         }

         if (sweepSteps != null) {
            sweep(now);
         }

         if (intervalNanos < 0L) {
            present();
         } else {
            long arcEnded = ARC_MARKERS ? ArcBridge.framesEnded() : -1L;
            long arcDone = arcEnded >= 0L ? ArcBridge.framesCompleted() : -1L;
            long ringWait = ArcBridge.lastBeginNanos();
            if (markerMode && pacing && arcDone >= 0L) {
               if (ringWait > 10000L) {
                  busyWaitNanos += ringWait;
               }

               if (busyWindowStart == 0L) {
                  startBusyWindow(now);
               } else if (now - busyWindowStart >= 250000000L) {
                  busyWindowsInRow = busyWaitNanos * 100L >= (now - busyWindowStart) * BUSY_PERCENT ? busyWindowsInRow + 1 : 0;
                  if (busyWindowsInRow >= 2) {
                     gpuBound = true;
                     calmRetires = 0;
                  }

                  startBusyWindow(now);
               }
            } else if (!markerMode && pacing && ringWait > 10000L) {
               calmRetires = 0;
               lastFenceWaitNanos = now;
            } else if (gpuBound && !markerMode && calmRetires >= 64 && now - lastFenceWaitNanos >= 2000000000L) {
               gpuBound = false;
            }

            boolean markers = arcDone >= 0L && !gpuBound;
            if (markers != markerMode) {
               switchConfirmation(markers);
            }

            int seq = (int)(submitted & 8191L);
            frameEnd[seq] = now;
            frameArc[seq] = arcEnded;
            submitted++;
            boolean fenced = false;
            if (markerMode) {
               if (now - lastFenceNanos >= fenceNanos) {
                  lastFenceNanos = now;
                  fenced = true;
               }
            } else {
               long gap = calmRetires < 64 ? 0L : fenceNanos;
               if (now - lastFenceNanos >= gap || submitted - fencedUpTo >= MAX_GROUP) {
                  if (FrameProf.ON) {
                     FrameProf.start("pd.fence");
                  }

                  insertFence(now);
                  if (FrameProf.ON) {
                     FrameProf.end();
                  }

                  fenced = true;
               }
            }

            boolean due;
            if (early >= 0) {
               due = early == 1;
               early = -1;
            } else {
               due = presentDue(now);
            }

            if (GpuProf.ON) {
               GpuProf.afterDisplayUpdate(ArcBridge.framesEnded(), due);
            }

            long traceShow = FrameTrace.ON ? System.nanoTime() : 0L;
            if (due) {
               if (FrameProf.ON) {
                  FrameProf.start("pd.swap");
               }

               present();
               if (FrameProf.ON) {
                  FrameProf.end();
               }
            } else {
               deferred++;
               long p1 = PROFILE ? System.nanoTime() : 0L;
               if (flushMode == 2 || fenced && flushMode == 1) {
                  if (FrameProf.ON) {
                     FrameProf.start("pd.flush");
                  }

                  GL11.glFlush();
                  if (FrameProf.ON) {
                     FrameProf.end();
                  }
               }

               long p2 = PROFILE ? System.nanoTime() : 0L;
               if (FrameProf.ON) {
                  FrameProf.start("pd.messages");
               }

               Display.processMessages();
               if (FrameProf.ON) {
                  FrameProf.end();
               }

               if (PROFILE) {
                  profFlush += p2 - p1;
                  profMessages = profMessages + (System.nanoTime() - p2);
                  profDeferred++;
               }
            }

            long traceConfirm = FrameTrace.ON ? System.nanoTime() : 0L;
            if (FrameProf.ON) {
               FrameProf.start("pd.retire");
            }

            if (markerMode) {
               confirmByMarkers(arcDone);
               if (submitted - completed >= 8190L) {
                  waitForMarkers(submitted - 1L - 4096L);
               }
            } else {
               while (fInFlight > AHEAD && state == 1) {
                  retireOldest();
               }
            }

            if (FrameProf.ON) {
               FrameProf.end();
            }

            if (FrameTrace.ON) {
               FrameTrace.frame(now, traceConfirm - traceShow, System.nanoTime() - traceConfirm, (due ? 1 : 0) | (markerMode ? 2 : 0) | (fenced ? 4 : 0));
            }

            frameStartNanos = System.nanoTime();
            if (PROFILE && ++profFrames % 20000L == 0L) {
               logProfile();
            }
         }
      } else {
         present();
      }
   }

   private static void insertFence(long now) {
      int slot = (fTail + fInFlight) % FENCE_RING;
      if (gpuTime) {
         GL33.glQueryCounter(queries[slot], 36392);
      }

      long p0 = PROFILE ? System.nanoTime() : 0L;
      fences[slot] = GL32.glFenceSync(37143, 0);
      if (PROFILE) {
         profFence = profFence + (System.nanoTime() - p0);
         profFences++;
      }

      fenceEnd[slot] = submitted;
      fencedUpTo = submitted;
      fInFlight++;
      fenceCount++;
      lastFenceNanos = now;
   }

   private static boolean presentDue(long now) {
      if (intervalNanos == 0L || mc.f_58088711.f_70387569) {
         return true;
      } else if (now < nextPresentNanos) {
         return false;
      } else if (TICK_AWARE && now - nextPresentNanos < 2500000L && tickSoon(now)) {
         if (!postponing) {
            postponing = true;
            postponed++;
         }

         return false;
      } else {
         postponing = false;
         nextPresentNanos = nextPresentNanos + intervalNanos;
         if (nextPresentNanos <= now) {
            nextPresentNanos = now + intervalNanos;
         }

         return true;
      }
   }

   private static boolean tickSoon(long now) {
      if (mc.f_26407825 != null && frameStartNanos != 0L) {
         C_82837181 t = ((MinecraftAccessor)mc).aetheris$timer();
         float speed = t.f_18308006;
         if (!(speed > 0.0F)) {
            return false;
         } else {
            long nextTick = frameStartNanos + (long)((1.0F - t.f_09102819) * (5.0E7F / speed));
            return nextTick - now < 1250000L + 2L * frameAvgNanos;
         }
      } else {
         return false;
      }
   }

   private static void present() {
      if (state != 1) {
         Display.update();
      } else {
         long t0 = System.nanoTime();
         boolean swaps = Display.isVisible() || Display.isDirty();
         Display.update();
         if (swaps) {
            presents++;
            swapNanos = swapNanos + (System.nanoTime() - t0);
         }
      }
   }

   private static void retireOldest() {
      GLSync f = fences[fTail];
      long p0 = PROFILE ? System.nanoTime() : 0L;
      int r = GL32.glClientWaitSync(f, 0, 0L);
      if (PROFILE) {
         profPoll = profPoll + (System.nanoTime() - p0);
      }

      if (r == 37147) {
         long t0 = System.nanoTime();

         do {
            r = GL32.glClientWaitSync(f, 1, 100000000L);
         } while (r == 37147 && System.nanoTime() - t0 < 5000000000L);

         lastFenceWaitNanos = System.nanoTime();
         waitNanos = waitNanos + (lastFenceWaitNanos - t0);
         if (pacing) {
            calmRetires = 0;
         }
      } else if (calmRetires < 64) {
         calmRetires++;
      }

      if (r != 37146 && r != 37148) {
         fail("glClientWaitSync returned 0x" + Integer.toHexString(r));
      } else {
         long gpuNs = gpuTime ? GL33.glGetQueryObjectui64(queries[fTail], 34918) : -1L;
         long p4 = PROFILE ? System.nanoTime() : 0L;
         GL32.glDeleteSync(f);
         if (PROFILE) {
            profDelete = profDelete + (System.nanoTime() - p4);
         }

         fences[fTail] = null;
         long end = fenceEnd[fTail];
         fTail = (fTail + 1) % FENCE_RING;
         fInFlight--;

         while (completed < end) {
            long cpu = frameEnd[(int)(completed & 8191L)];
            completed++;
            AetherisClient.onRenderedFrame(cpu, completed == end ? gpuNs : -1L);
         }
      }
   }

   private static void switchConfirmation(boolean markers) {
      boolean log = confirmationSwitches++ < 4L;
      if (markers) {
         drain();
         markerMode = true;
         busyWindowStart = 0L;
         busyWindowsInRow = 0;
         if (log) {
            AetherisClient.LOGGER.info("[presentdefer] frames are confirmed from ARC's end-of-frame markers (no GL fences)");
         }
      } else {
         markerMode = false;
         fencedUpTo = completed;
         if (log) {
            AetherisClient.LOGGER
               .info("[presentdefer] frames are confirmed with GL fences ({})", gpuBound ? "GPU-bound: a fence per frame" : "ARC markers unavailable");
         }
      }
   }

   private static void confirmByMarkers(long arcDone) {
      while (completed < submitted) {
         int seq = (int)(completed & 8191L);
         if (frameArc[seq] <= arcDone) {
            completed++;
            markerFrames++;
            AetherisClient.onRenderedFrame(frameEnd[seq], -1L);
            continue;
         }
         break;
      }
   }

   private static void waitForMarkers(long lastSeq) {
      GL11.glFlush();
      long t0 = System.nanoTime();

      while (completed <= lastSeq && completed < submitted) {
         long done = ArcBridge.framesCompleted();
         if (done < 0L) {
            switchConfirmation(false);
            return;
         }

         confirmByMarkers(done);
         if (completed > lastSeq || System.nanoTime() - t0 > 5000000000L) {
            break;
         }

         Thread.yield();
      }

      waitNanos = waitNanos + (System.nanoTime() - t0);
   }

   public static void drain() {
      if (state == 1) {
         if (markerMode) {
            waitForMarkers(submitted - 1L);
            if (markerMode) {
               return;
            }
         }

         if (submitted > fencedUpTo) {
            insertFence(System.nanoTime());
         }

         while (fInFlight > 0 && state == 1) {
            retireOldest();
         }
      }
   }

   private static void logProfile() {
      long fe = Math.max(1L, profFences);
      AetherisClient.LOGGER
         .info(
            String.format(
               Locale.ROOT,
               "[presentdefer] profile: %.2f frames per fence | per fence (us): glFenceSync %.2f, poll %.2f, delete %.2f | per deferred frame (us): flush %.2f, processMessages %.2f",
               (double)profFrames / fe,
               profFence / 1000.0 / fe,
               profPoll / 1000.0 / fe,
               profDelete / 1000.0 / fe,
               profFlush / 1000.0 / Math.max(1L, profDeferred),
               profMessages / 1000.0 / Math.max(1L, profDeferred)
            )
         );
      profMessages = 0L;
      profFlush = 0L;
      profDelete = 0L;
      profPoll = 0L;
      profFence = 0L;
      profFrames = 0L;
      profDeferred = 0L;
      profFences = 0L;
   }

   private static void init(Minecraft minecraft) {
      mc = minecraft;
      ContextCapabilities caps = GLContext.getCapabilities();
      if (!caps.OpenGL32) {
         state = -1;
         AetherisClient.LOGGER.warn("[presentdefer] GL 3.2 sync objects unavailable: presenting every frame");
      } else {
         gpuTime = GPU_TIME_WANTED && caps.OpenGL33;
         if (gpuTime) {
            for (int i = 0; i < FENCE_RING; i++) {
               queries[i] = GL15.glGenQueries();
            }
         }

         int hz = 0;

         try {
            hz = Display.getDesktopDisplayMode().getFrequency();
         } catch (RuntimeException var7) {
         }

         if (FIXED_HZ <= 0.0 && (SWEEP == null || SWEEP.trim().isEmpty())) {
            monitor = ArcBridge.monitor(hz);
            if (monitor != null) {
               hz = monitor.refreshHz();
            }
         }

         refreshHz = hz > 1 ? hz : 60.0;
         state = 1;
         if (SWEEP != null && !SWEEP.trim().isEmpty()) {
            String spec = SWEEP.trim();
            int colon = spec.lastIndexOf(58);
            double seconds = 8.0;
            if (colon > 0) {
               seconds = Double.parseDouble(spec.substring(colon + 1).trim());
               spec = spec.substring(0, colon);
            }

            sweepSteps = spec.split(",");
            sweepStepNanos = (long)(seconds * 1.0E9);
            setPolicy(sweepSteps[0].trim());
         } else if (FIXED_HZ > 0.0) {
            setPolicy(FIXED_HZ + "hz");
         } else {
            setPolicy(Double.toString(PER_REFRESH));
         }

         AetherisClient.LOGGER
            .info(
               "[presentdefer] on: display {} Hz, at most {} fences in flight, policy {}{}{}",
               hz > 0 ? Integer.toString(hz) : "unknown (60 assumed)",
               AHEAD,
               policy,
               gpuTime ? ", GPU timestamps" : "",
               sweepSteps != null ? ", sweep " + SWEEP : ""
            );
      }
   }

   private static void setPolicy(String step) {
      double fenceUs = FENCE_US;
      String flush = FLUSH;
      boolean pace = PACE;
      String[] parts = step.split("/");
      String s = parts[0];
      if (parts.length > 1) {
         flush = parts[1];
      }

      if (parts.length > 2) {
         pace = !"nopace".equalsIgnoreCase(parts[2]);
      }

      pacing = pace;
      calmRetires = 64;
      flushMode = "frame".equalsIgnoreCase(flush) ? 2 : ("none".equalsIgnoreCase(flush) ? 0 : 1);
      int at = s.indexOf(64);
      if (at > 0) {
         fenceUs = Double.parseDouble(s.substring(at + 1));
         s = s.substring(0, at);
      }

      long interval;
      if ("off".equalsIgnoreCase(s)) {
         drain();
         interval = -1L;
      } else if (s.toLowerCase(Locale.ROOT).endsWith("hz")) {
         double rate = Double.parseDouble(s.substring(0, s.length() - 2));
         interval = rate > 0.0 ? (long)(1.0E9 / rate) : 0L;
      } else {
         double k = Double.parseDouble(s);
         double rate = k * refreshHz;
         if (rate > MAX_HZ) {
            rate = Math.max(MAX_HZ, 2.0 * refreshHz);
         }

         interval = k > 0.0 ? (long)(1.0E9 / rate) : 0L;
      }

      intervalNanos = interval;
      fenceNanos = (long)(Math.max(0.0, fenceUs) * 1000.0);
      nextPresentNanos = 0L;
      if (interval < 0L) {
         policy = "off";
      } else if (interval == 0L) {
         policy = String.format(Locale.ROOT, "every frame, fence every %.0f us, flush %s%s", fenceUs, flush, pace ? "" : ", no pacing");
      } else {
         policy = String.format(
            Locale.ROOT, "%s = %.0f presents/s, fence every %.0f us, flush %s%s", s, 1.0E9 / interval, fenceUs, flush, pace ? "" : ", no pacing"
         );
      }
   }

   public static void restartSweep() {
      if (sweepSteps != null && state == 1) {
         sweepIndex = -1;
         setPolicy(sweepSteps[0].trim());
         AetherisClient.LOGGER.info("[presentdefer] sweep restarted: {}", policy);
      }
   }

   private static void sweep(long now) {
      if (sweepIndex < 0) {
         sweepIndex = 0;
         sweepStepStart = now;
      } else {
         if (now - sweepStepStart >= sweepStepNanos && sweepIndex + 1 < sweepSteps.length) {
            sweepIndex++;
            sweepStepStart = now;
            setPolicy(sweepSteps[sweepIndex].trim());
            AetherisClient.LOGGER.info("[presentdefer] sweep step {}: {}", sweepIndex, policy);
         }
      }
   }

   private static void fail(String why) {
      AetherisClient.LOGGER.error("[presentdefer] {}: presenting every frame from now on", why);

      for (int i = 0; i < FENCE_RING; i++) {
         if (fences[i] != null) {
            GL32.glDeleteSync(fences[i]);
            fences[i] = null;
         }
      }

      fInFlight = 0;
      state = -1;
   }

   public static boolean countsGpuFrames() {
      return state == 1 && intervalNanos >= 0L;
   }

   public static long presents() {
      return presents;
   }

   public static long completedFrames() {
      return completed;
   }

   public static long submittedFrames() {
      return submitted;
   }

   public static long deferredFrames() {
      return deferred;
   }

   public static long fences() {
      return fenceCount;
   }

   public static long markerConfirmedFrames() {
      return markerFrames;
   }

   public static boolean markerMode() {
      return markerMode;
   }

   private static void startBusyWindow(long now) {
      busyWindowStart = now;
      busyWaitNanos = 0L;
   }

   public static long postponedPresents() {
      return postponed;
   }

   public static long confirmationSwitches() {
      return confirmationSwitches;
   }

   public static long swapNanos() {
      return swapNanos;
   }

   public static long fenceWaitNanos() {
      return waitNanos;
   }

   public static boolean gpuTimestamps() {
      return gpuTime;
   }

   public static long intervalNanos() {
      return state == 1 ? intervalNanos : -1L;
   }

   public static long fenceIntervalNanos() {
      return fenceNanos;
   }

   public static int sweepStep() {
      return sweepSteps == null ? -1 : Math.max(0, sweepIndex);
   }

   public static String policy() {
      return state == 1 ? policy : "unavailable";
   }

   public static int onDebugFps(int vanillaLoopFrames) {
      long c = completed;
      long p = presents;
      int rendered = (int)(c - f3Completed);
      lastPresents = (int)(p - f3Presents);
      f3Completed = c;
      f3Presents = p;
      lastLoopFrames = vanillaLoopFrames;
      if (!countsGpuFrames()) {
         lastRendered = vanillaLoopFrames;
         return vanillaLoopFrames;
      } else {
         lastRendered = rendered;
         return rendered;
      }
   }

   public static int lastLoopFrames() {
      return lastLoopFrames;
   }

   public static String debugLine() {
      if (lastRendered != debugLineRendered || lastPresents != debugLinePresents || debugLine == null) {
         debugLineRendered = lastRendered;
         debugLinePresents = lastPresents;
         if (state != 1) {
            debugLine = "Aetheris present defer: " + policy();
         } else if (!countsGpuFrames()) {
            debugLine = String.format(
               Locale.ROOT, "Aetheris: %d fps (game loop), %d presents/s, present defer off", Math.max(0, lastRendered), Math.max(0, lastPresents)
            );
         } else {
            debugLine = RendererStatus.frameLine(Math.max(0, lastRendered), Math.max(0, lastPresents), markerMode);
         }
      }

      return debugLine;
   }
}
