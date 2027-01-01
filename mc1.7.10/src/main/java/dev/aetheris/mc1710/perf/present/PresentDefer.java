package dev.aetheris.mc1710.perf.present;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.mixin.MinecraftAccessor;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_82837181;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.lwjgl.opengl.ContextCapabilities;
import org.lwjgl.opengl.Display;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GLContext;
import org.lwjgl.opengl.GLSync;

public final class PresentDefer {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final double PER_REFRESH = number("aetheris.presentdefer.perrefresh", 4.0);
   private static final double FIXED_HZ = number("aetheris.presentdefer.hz", 0.0);
   private static final double MAX_HZ = number("aetheris.presentdefer.maxhz", 500.0);
   private static final double MIN_PER_REFRESH = 2.0;
   private static final double FENCE_US = number("aetheris.presentdefer.fenceus", 1000.0);
   private static final int AHEAD = Math.max(1, Math.min(8, (int)number("aetheris.presentdefer.ahead", 3.0)));
   private static final int CALM_RETIRES = 64;
   private static final boolean TICK_AWARE = !"false".equals(System.getProperty("aetheris.presentdefer.tickaware"));
   private static final long TICK_POSTPONE_MAX_NANOS = 2500000L;
   private static final long TICK_SLACK_NANOS = 1250000L;
   private static long frameAvgNanos;
   private static long lastUpdateNanos;
   private static long frameStartNanos;
   private static long postponed;
   private static boolean postponing;
   private static final int FRAME_RING = 8192;
   private static final int FRAME_MASK = 8191;
   private static final int MAX_GROUP = 8192 / (AHEAD + 2);
   private static final long[] frameEnd = new long[8192];
   private static final int FENCE_RING = AHEAD + 1;
   private static final GLSync[] fences = new GLSync[FENCE_RING];
   private static final long[] fenceEnd = new long[FENCE_RING];
   private static int fTail;
   private static int fInFlight;
   private static long fencedUpTo;
   private static long lastFenceNanos;
   private static int calmRetires = 64;
   private static final int UNINITIALISED = 0;
   private static final int READY = 1;
   private static final int UNAVAILABLE = -1;
   private static int state = 0;
   private static Minecraft mc;
   private static boolean loopCall;
   private static boolean loopRendered;
   private static long intervalNanos;
   private static long fenceNanos;
   private static long nextPresentNanos;
   private static String policy = "?";
   private static long submitted;
   private static long completed;
   private static long presents;
   private static long deferred;
   private static long swapNanos;
   private static long waitNanos;
   private static long f3Completed;
   private static long f3Presents;
   private static int lastPresents = -1;
   private static int lastLoopFrames = -1;

   private PresentDefer() {
   }

   public static void markLoopFrame(boolean rendered) {
      loopCall = true;
      loopRendered = rendered;
   }

   public static void update(Minecraft minecraft) {
      boolean loop = loopCall;
      boolean rendered = loopRendered;
      loopCall = false;
      loopRendered = false;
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
         if (rendered) {
            frameEnd[(int)(submitted & 8191L)] = now;
            submitted++;
            long gap = calmRetires < 64 ? 0L : fenceNanos;
            if (now - lastFenceNanos >= gap || submitted - fencedUpTo >= MAX_GROUP) {
               insertFence(now);
            }
         }

         boolean due = presentDue(now);
         if (rendered && PresentGpuTimes.ENABLED) {
            PresentGpuTimes.frameEnd(due, now);
         }

         if (due) {
            present();
            if (rendered && PresentGpuTimes.ENABLED) {
               PresentGpuTimes.afterSwap();
            }
         } else {
            deferred++;
            GL11.glFlush();
            Display.processMessages();
         }

         while (fInFlight > AHEAD && state == 1) {
            retireOldest();
         }

         frameStartNanos = System.nanoTime();
      } else {
         present();
      }
   }

   private static void init(Minecraft minecraft) {
      mc = minecraft;
      ContextCapabilities caps = GLContext.getCapabilities();
      if (!caps.OpenGL32) {
         state = -1;
         LOGGER.warn("[presentdefer] GL 3.2 sync objects unavailable: presenting every frame");
      } else {
         int hz = 0;

         try {
            hz = Display.getDesktopDisplayMode().getFrequency();
         } catch (RuntimeException var7) {
         }

         double refresh = hz > 1 ? hz : 60.0;
         double rate;
         if (FIXED_HZ > 0.0) {
            rate = FIXED_HZ;
         } else {
            rate = PER_REFRESH * refresh;
            if (rate > MAX_HZ) {
               rate = Math.max(MAX_HZ, 2.0 * refresh);
            }
         }

         intervalNanos = !(rate > 0.0) || !(FIXED_HZ > 0.0) && !(PER_REFRESH > 0.0) ? 0L : (long)(1.0E9 / rate);
         fenceNanos = (long)(Math.max(0.0, FENCE_US) * 1000.0);
         policy = intervalNanos == 0L ? "every frame" : String.format(Locale.ROOT, "%.0f presents/s", 1.0E9 / intervalNanos);
         state = 1;
         LOGGER.info(
            "[presentdefer] on: display {} Hz, {}, a fence every {} us, at most {} in flight, tick-aware {}",
            hz > 1 ? Integer.toString(hz) : "unknown (60 assumed)",
            policy,
            (long)FENCE_US,
            AHEAD,
            TICK_AWARE
         );
      }
   }

   private static void insertFence(long now) {
      int slot = (fTail + fInFlight) % FENCE_RING;
      fences[slot] = GL32.glFenceSync(37143, 0);
      fenceEnd[slot] = submitted;
      fencedUpTo = submitted;
      fInFlight++;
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

   public static long postponedPresents() {
      return postponed;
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
      int r = GL32.glClientWaitSync(f, 0, 0L);
      if (r == 37147) {
         long t0 = System.nanoTime();

         do {
            r = GL32.glClientWaitSync(f, 1, 100000000L);
         } while (r == 37147 && System.nanoTime() - t0 < 5000000000L);

         waitNanos = waitNanos + (System.nanoTime() - t0);
         calmRetires = 0;
      } else if (calmRetires < 64) {
         calmRetires++;
      }

      if (r != 37146 && r != 37148) {
         fail("glClientWaitSync returned 0x" + Integer.toHexString(r));
      } else {
         GL32.glDeleteSync(f);
         fences[fTail] = null;
         long end = fenceEnd[fTail];
         fTail = (fTail + 1) % FENCE_RING;
         fInFlight--;

         while (completed < end) {
            long cpu = frameEnd[(int)(completed & 8191L)];
            completed++;
            AetherisClient.onRenderedFrame(cpu);
         }
      }
   }

   private static void fail(String why) {
      LOGGER.error("[presentdefer] {}: presenting every frame from now on", why);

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
      return state == 1;
   }

   public static int onDebugFps(int vanillaLoopFrames) {
      long c = completed;
      long p = presents;
      int rendered = (int)(c - f3Completed);
      lastPresents = (int)(p - f3Presents);
      f3Completed = c;
      f3Presents = p;
      lastLoopFrames = vanillaLoopFrames;
      return countsGpuFrames() ? rendered : vanillaLoopFrames;
   }

   public static String debugInfo(String vanillaLine) {
      return countsGpuFrames() && vanillaLine != null ? vanillaLine + ", " + Math.max(0, lastPresents) + " presents" : vanillaLine;
   }

   public static long presents() {
      return presents;
   }

   public static long swapNanos() {
      return swapNanos;
   }

   public static long fenceWaitNanos() {
      return waitNanos;
   }

   public static long intervalNanos() {
      return countsGpuFrames() ? intervalNanos : -1L;
   }

   public static int lastLoopFrames() {
      return lastLoopFrames;
   }

   private static double number(String key, double fallback) {
      String v = System.getProperty(key);
      if (v != null && !v.trim().isEmpty()) {
         try {
            return Double.parseDouble(v.trim());
         } catch (NumberFormatException var5) {
            return fallback;
         }
      } else {
         return fallback;
      }
   }
}
