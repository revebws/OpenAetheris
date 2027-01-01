package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.compat.CompatRecorder;
import dev.aetheris.mc189.diag.NativeCpu;
import dev.aetheris.mc189.diag.ParallelLayout;
import dev.aetheris.mc189.perf.GlDirect;
import dev.aetheris.mc189.perf.Opt;
import dev.aetheris.mc189.perf.limits.EntityLimits;
import dev.aetheris.mc189.perf.limits.NameTagBatch;
import dev.aetheris.mc189.perf.mixin.arcentity.MinecraftTimerAccessor;
import dev.aetheris.mc189.perf.mixin.parallel.AbstractTextureParallelAccessor;
import dev.aetheris.mc189.perf.mixin.parallel.RenderManagerParallelAccessor;
import dev.aetheris.mc189.shaders.Shaders;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.VarHandle;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.locks.LockSupport;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_29751036;
import net.minecraft.unmapped.C_32232284;
import net.minecraft.unmapped.C_32974152;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_40996800;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_45915694;
import net.minecraft.unmapped.C_53593123;
import net.minecraft.unmapped.C_65241354;
import net.minecraft.unmapped.C_66554568;
import net.minecraft.unmapped.C_75568734;
import net.minecraft.unmapped.C_83717615;
import net.minecraft.unmapped.C_88708284;
import net.minecraft.unmapped.C_97448347;

public final class ParallelEntities {
   public static final boolean ON = Opt.parallelRequested();
   public static final boolean CHECK = ON && Boolean.getBoolean("aetheris.diag.parallelCheck");
   static Thread helperThread;
   public static boolean window;
   static C_53593123<?> stand;
   private static boolean hardware;
   private static boolean decided;
   private static boolean failed;
   private static boolean abOn = true;
   private static boolean looping;
   private static C_32974152[] list = new C_32974152[256];
   private static int listCount;
   private static int frame;
   private static float partialTicks;
   private static double renderX;
   private static double renderY;
   private static double renderZ;
   private static C_40996800 player;
   private static boolean jobBatch;
   private static boolean lastBatch;
   private static final int[] START = new int[6];
   private static volatile int job;
   private static final int[] HAND = new int[128];
   private static final int DONE = 32;
   private static final int FINISHED = 64;
   private static final int STOP = 96;
   private static final VarHandle INT = MethodHandles.arrayElementVarHandle(int[].class);
   private static final int RES = 16;
   private static final int R_OK = 0;
   private static final int R_REC_FROM = 1;
   private static final int R_REC_TO = 2;
   private static final int R_LOG_FROM = 3;
   private static final int R_LOG_TO = 4;
   private static final int R_LAB_FROM = 5;
   private static final int R_LAB_TO = 6;
   private static final int R_YAW = 7;
   private static final int R_LIGHT_S = 8;
   private static final int R_LIGHT_T = 9;
   private static final int R_X = 10;
   private static final int R_Y = 12;
   private static final int R_Z = 14;
   private static C_32974152[] seen = new C_32974152[256];
   private static int[] res = new int[4112];
   private static int[] endState = CHECK ? new int[1536] : null;
   private static String[] why = new String[256];
   private static int[] recs = new int[32768];
   private static int[] keys = new int[6144];
   private static int[] log = new int[16384];
   private static String[] labText = new String[512];
   private static float[] labF = new float[3072];
   private static volatile boolean grow;
   static final boolean CPU_DIAG = ON && Boolean.getBoolean("aetheris.diag.parallelCpu");
   private static final int[] PIN = pins(ON ? System.getProperty("aetheris.diag.parallelPin") : null);
   static final boolean FULL_REPLAY = ON && Boolean.getBoolean("aetheris.diag.parallelFullReplay");
   static final long SPIN_NS = ON ? Long.getLong("aetheris.diag.parallelSpin", 0L) * 1000L : 0L;
   static final String SPIN_KIND = ON ? System.getProperty("aetheris.diag.parallelSpinKind", "alu") : "alu";
   static final boolean LATE_WAKE = ON && Boolean.getBoolean("aetheris.diag.parallelLateWake");
   private static final int[] NEXT_START = new int[6];
   private static boolean startKnown;
   private static boolean lastWanted;
   private static boolean earlyJob;
   static final boolean DISCARD = ON && Boolean.getBoolean("aetheris.diag.parallelDiscard");
   static final boolean IDLE = ON && Boolean.getBoolean("aetheris.diag.parallelIdle");
   static final boolean LAYOUT = ON && Boolean.getBoolean("aetheris.diag.parallelLayout");
   private static final long[] CPU_PAIRS = new long[4];
   private static final long[] CLIENT_CPUS = new long[64];
   private static final long[] HELPER_CPUS = new long[64];
   private static boolean clientPinned;
   private static ParallelEntities.Lane lane;
   private static final Map<String, long[]> WHY = new HashMap<>();
   private static long checks;
   private static long checkRecordDiffs;
   private static long checkStateDiffs;
   private static long checkLogDiffs;
   private static long checkLabelDiffs;
   private static long checkClientAborts;
   private static int checkLogged;
   private static int rows;
   private static int[] clientLog = CHECK ? new int[4096] : null;
   private static int clientLogLen;
   private static boolean checkLogging;
   private static int[] sinkRecs = CHECK ? new int[4096] : null;
   private static int[] sinkKeys = CHECK ? new int[768] : null;
   private static int sinkLen;
   static boolean sinkOn;
   private static final int[] CHECK_STATE = new int[6];
   private static final int K_ALPHA = 0;
   private static final int K_ALPHA_FUNC = 1;
   private static final int K_LIGHTING = 2;
   private static final int K_LIGHT = 3;
   private static final int K_COLOR_MATERIAL = 11;
   private static final int K_COLOR_MATERIAL_MODE = 12;
   private static final int K_DEPTH = 13;
   private static final int K_DEPTH_FUNC = 14;
   private static final int K_DEPTH_MASK = 15;
   private static final int K_BLEND = 16;
   private static final int K_BLEND_FUNCS = 17;
   private static final int K_FOG = 18;
   private static final int K_CULL = 19;
   private static final int K_CULL_FACE = 20;
   private static final int K_OFFSET = 21;
   private static final int K_OFFSET_VALUES = 22;
   private static final int K_TEXTURE = 23;
   private static final int K_BIND = 31;
   private static final int K_NORMALIZE = 39;
   private static final int K_SHADE = 40;
   private static final int K_RESCALE = 41;
   private static final int K_COLOR_MASK = 42;
   private static final int K_COLOR = 43;
   private static final int K_RESET_COLOR = 44;
   private static final int K_UNIT = 45;
   private static final int KEYS = 46;
   public static final int ALPHA_OFF = 1;
   public static final int ALPHA_ON = 2;
   public static final int ALPHA_FUNC = 3;
   public static final int LIGHTING_ON = 4;
   public static final int LIGHTING_OFF = 5;
   public static final int LIGHT_ON = 6;
   public static final int LIGHT_OFF = 7;
   public static final int COLOR_MATERIAL_ON = 8;
   public static final int COLOR_MATERIAL_OFF = 9;
   public static final int COLOR_MATERIAL = 10;
   public static final int DEPTH_OFF = 11;
   public static final int DEPTH_ON = 12;
   public static final int DEPTH_FUNC = 13;
   public static final int DEPTH_MASK = 14;
   public static final int BLEND_OFF = 15;
   public static final int BLEND_ON = 16;
   public static final int BLEND_FUNC = 17;
   public static final int BLEND_SEPARATE = 18;
   public static final int FOG_ON = 19;
   public static final int FOG_OFF = 20;
   public static final int CULL_ON = 21;
   public static final int CULL_OFF = 22;
   public static final int CULL_FACE = 23;
   public static final int OFFSET_ON = 24;
   public static final int OFFSET_OFF = 25;
   public static final int OFFSET = 26;
   public static final int ACTIVE_TEXTURE = 27;
   public static final int TEXTURE_ON = 28;
   public static final int TEXTURE_OFF = 29;
   public static final int BIND = 30;
   public static final int NORMALIZE_ON = 31;
   public static final int NORMALIZE_OFF = 32;
   public static final int SHADE = 33;
   public static final int RESCALE_ON = 34;
   public static final int RESCALE_OFF = 35;
   public static final int COLOR_MASK = 36;
   public static final int COLOR4 = 37;
   public static final int COLOR3 = 38;
   public static final int RESET_COLOR = 39;
   private static final String[] OP_NAMES = new String[]{
      "?",
      "alphaOff",
      "alphaOn",
      "alphaFunc",
      "lightingOn",
      "lightingOff",
      "lightOn",
      "lightOff",
      "colorMaterialOn",
      "colorMaterialOff",
      "colorMaterial",
      "depthOff",
      "depthOn",
      "depthFunc",
      "depthMask",
      "blendOff",
      "blendOn",
      "blendFunc",
      "blendSeparate",
      "fogOn",
      "fogOff",
      "cullOn",
      "cullOff",
      "cullFace",
      "offsetOn",
      "offsetOff",
      "offset",
      "activeTexture",
      "textureOn",
      "textureOff",
      "bind",
      "normalizeOn",
      "normalizeOff",
      "shade",
      "rescaleOn",
      "rescaleOff",
      "colorMask",
      "color4",
      "color3",
      "resetColor"
   };
   private static final int[] OP_ARGS = new int[]{
      0, 0, 0, 2, 0, 0, 1, 1, 0, 0, 2, 0, 0, 1, 1, 0, 0, 2, 4, 0, 0, 0, 0, 1, 0, 0, 2, 1, 0, 0, 1, 0, 0, 1, 0, 0, 4, 4, 3, 0
   };
   private static boolean skipColor4;

   private static int at(int slot) {
      return (slot + 1) * 16;
   }

   private static long getLong(int[] a, int i) {
      return (long)a[i + 1] << 32 | a[i] & 4294967295L;
   }

   private static void putLong(int[] a, int i, long v) {
      a[i] = (int)v;
      a[i + 1] = (int)(v >>> 32);
   }

   private static int done() {
      return (int)INT.getAcquire((int[])HAND, (int)32);
   }

   private static void setDone(int v) {
      INT.setRelease((int[])HAND, (int)32, (int)v);
   }

   private static int finished() {
      return (int)INT.getAcquire((int[])HAND, (int)64);
   }

   private static void setFinished(int v) {
      INT.setRelease((int[])HAND, (int)64, (int)v);
   }

   private static boolean stopped() {
      return (int)INT.getAcquire((int[])HAND, (int)96) != 0;
   }

   private static void setStop(boolean v) {
      INT.setRelease((int[])HAND, (int)96, (int)(v ? 1 : 0));
   }

   private ParallelEntities() {
   }

   private static void worldLeft() {
      Arrays.fill(seen, 0, ParallelEntities.C.seenCount, null);
      ParallelEntities.C.seenCount = 0;
      if (!window) {
         Arrays.fill(list, 0, listCount, null);
         listCount = 0;
         player = null;
      }
   }

   private static boolean wanted(C_32232284 rm) {
      if (ON && !failed && abOn) {
         if (!decided) {
            decided = true;
            int cpus = Runtime.getRuntime().availableProcessors();
            boolean integrated = CompatRecorder.deferAvailable();
            hardware = cpus > 2 && !integrated && GlDirect.ON && GlDirect.ARC && !GlDirect.AB;
            AetherisClient.LOGGER
               .info(
                  "[arc] parallel: {} ({} CPUs, {} GPU, gldirect {}){}",
                  hardware ? "on" : "off",
                  cpus,
                  integrated ? "integrated" : "discrete",
                  GlDirect.ON ? "on" : "off",
                  CHECK ? ", check mode" : ""
               );
         }

         return hardware
            && (EntityCapture.noVanilla || NameTagBatch.isActive())
            && !EntitySort.ON
            && !EntityCapture.AB
            && !JitGate.AB
            && !JitGate.CHECK
            && !ModelDirect.CHECK
            && !Shaders.active()
            && !rm.m_06540705()
            && !EntityLimits.ANY;
      } else {
         return false;
      }
   }

   public static void early(Minecraft mc, float pt) {
      if (window) {
         close();
      }

      earlyJob = false;
      if (!LATE_WAKE && startKnown && lastWanted && abOn && !failed) {
         C_32232284 rm = mc.m_64046137();
         C_42232651 view = mc.m_67314413();
         if (view != null && rm.f_95552023 == view && rm.f_66534697 == mc.f_26407825) {
            System.arraycopy(NEXT_START, 0, START, 0, START.length);
            double x = view.f_09368719 + (view.f_78826675 - view.f_09368719) * pt;
            double y = view.f_93723721 + (view.f_31030949 - view.f_93723721) * pt;
            double z = view.f_84066837 + (view.f_97691941 - view.f_84066837) * pt;
            earlyJob = hand(mc, true, true, pt, x, y, z);
         }
      }
   }

   static void open(Minecraft mc) {
      state(EntityCapture.MAIN, ArcTerrainBridge.alphaRef, NEXT_START, 0);
      C_32232284 rm = mc.m_64046137();
      boolean want = wanted(rm);
      lastWanted = want;
      lastBatch = NameTagBatch.isActive();
      startKnown = true;
      if (earlyJob) {
         earlyJob = false;
         if (want) {
            looping = true;
         } else {
            close();
         }
      } else {
         RenderManagerParallelAccessor p = (RenderManagerParallelAccessor)rm;
         System.arraycopy(NEXT_START, 0, START, 0, START.length);
         hand(
            mc,
            want,
            false,
            ((MinecraftTimerAccessor)mc).aetheris$timer().f_09102819,
            p.aetheris$parRenderX(),
            p.aetheris$parRenderY(),
            p.aetheris$parRenderZ()
         );
      }
   }

   private static boolean hand(Minecraft mc, boolean want, boolean early, float pt, double rx, double ry, double rz) {
      C_32232284 rm = mc.m_64046137();
      int n0 = ParallelEntities.C.seenCount;
      ParallelEntities.C.seenCount = 0;
      looping = false;
      if (!want) {
         Arrays.fill(seen, 0, n0, null);
         return false;
      } else {
         looping = !early;
         if (stand == null) {
            if (!StandCopies.build(rm)) {
               failed = true;
               looping = false;
            }

            Arrays.fill(seen, 0, n0, null);
            return false;
         } else if (n0 == 0) {
            return false;
         } else {
            if (helperThread == null) {
               Thread t = new Thread(ParallelEntities::helperMain, "Aetheris entity helper");
               t.setDaemon(true);
               helperThread = t;
               t.start();
            } else if (!helperThread.isAlive()) {
               Arrays.fill(seen, 0, n0, null);
               fail("the helper thread ended");
               return false;
            }

            if (grow) {
               grow = false;
               recs = new int[recs.length * 2];
               keys = new int[keys.length * 2];
               log = new int[log.length * 2];
               labText = new String[labText.length * 2];
               labF = new float[labF.length * 2];
            }

            int f = ++frame;
            C_32974152[] l = list;
            if (l.length < n0) {
               int c = Math.max(n0, l.length * 2);
               l = list = new C_32974152[c];
               res = new int[(c + 1) * 16];
               why = new String[c];
               if (CHECK) {
                  endState = new int[c * 6];
               }
            }

            int n = 0;

            for (int i = 0; i < n0; i++) {
               C_32974152 e = seen[i];
               seen[i] = null;
               if (!e.f_42219270 && ((ParallelEntities.Slot)e).aetheris$parFrame() != f && takes(e)) {
                  ((ParallelEntities.Slot)e).aetheris$setPar(f, n);
                  l[n++] = e;
               }
            }

            if (listCount > n) {
               Arrays.fill(l, n, listCount, null);
            }

            listCount = n;
            partialTicks = pt;
            jobBatch = early ? lastBatch : NameTagBatch.isActive();
            renderX = rx;
            renderY = ry;
            renderZ = rz;
            player = mc.f_28396371;
            StandCopies.sync();
            ModelBake.syncHelper();
            if (PIN != null && !clientPinned) {
               clientPinned = true;
               AetherisClient.LOGGER
                  .info(
                     "[arc] parallel: client thread pinned to processor {} (previous mask {})",
                     PIN[0],
                     Long.toHexString(NativeCpu.setThreadAffinity(1L << PIN[0]))
                  );
            }

            ParallelEntities.C.jobs++;
            ParallelEntities.C.stands += n;
            if (!IDLE) {
               ParallelEntities.C.knownDone = 0;
               setDone(0);
               setStop(false);
               window = true;
               job = f;
               LockSupport.unpark(helperThread);
               return true;
            } else {
               for (int ix = 0; ix < n; ix++) {
                  res[at(ix) + 0] = 0;
                  why[ix] = "idle (diagnostic)";
               }

               setDone(Integer.MAX_VALUE);
               setFinished(f);
               setStop(false);
               window = true;
               return true;
            }
         }
      }
   }

   private static boolean takes(C_32974152 e) {
      return true;
   }

   public static void reach(C_42232651 e) {
      ParallelEntities.Slot s = (ParallelEntities.Slot)e;
      if (s.aetheris$parFrame() == frame) {
         int slot = s.aetheris$parSlot();
         if (ParallelEntities.C.knownDone <= slot && (ParallelEntities.C.knownDone = done()) <= slot) {
            waitFor(slot);
         }
      }
   }

   private static void waitFor(int slot) {
      long t0 = System.nanoTime();
      int spins = 0;

      int d;
      while ((d = done()) <= slot) {
         Thread.onSpinWait();
         if (++spins == 1048576) {
            spins = 0;
            if (!helperThread.isAlive()) {
               fail("the helper thread ended");
               return;
            }
         }
      }

      ParallelEntities.C.knownDone = d;
      ParallelEntities.C.waitNs = ParallelEntities.C.waitNs + (System.nanoTime() - t0);
   }

   static boolean run(C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z, float yaw, float pt) {
      if (looping) {
         if (ParallelEntities.C.seenCount == seen.length) {
            seen = Arrays.copyOf(seen, ParallelEntities.C.seenCount * 2);
         }

         seen[ParallelEntities.C.seenCount++] = (C_32974152)e;
      }

      if (window) {
         ParallelEntities.Slot s = (ParallelEntities.Slot)e;
         if (s.aetheris$parFrame() == frame) {
            int slot = s.aetheris$parSlot();
            if (ParallelEntities.C.knownDone <= slot && (ParallelEntities.C.knownDone = done()) <= slot) {
               waitFor(slot);
            }

            if (window && usable(slot, x, y, z, yaw, pt)) {
               if (CHECK) {
                  return check(slot, render, e, x, y, z, yaw, pt);
               }

               merge(slot);
               ParallelEntities.C.merged++;
               return true;
            }

            ParallelEntities.C.fallbacks++;
            count(why[slot] != null ? why[slot] : "call differs");
         }
      }

      return EntityCapture.MAIN.run(render, e, x, y, z, yaw, pt);
   }

   private static boolean usable(int slot, double x, double y, double z, float yaw, float pt) {
      int[] r = res;
      int a = at(slot);
      if (r[a + 0] == 0) {
         return false;
      } else if (DISCARD) {
         why[slot] = "discard (diagnostic)";
         return false;
      } else {
         EntityCapture m = EntityCapture.MAIN;
         if (Double.doubleToRawLongBits(x) != getLong(r, a + 10)
            || Double.doubleToRawLongBits(y) != getLong(r, a + 12)
            || Double.doubleToRawLongBits(z) != getLong(r, a + 14)
            || Float.floatToRawIntBits(yaw) != r[a + 7]
            || Float.floatToRawIntBits(pt) != Float.floatToRawIntBits(partialTicks)
            || Float.floatToRawIntBits(m.lightS) != r[a + 8]
            || Float.floatToRawIntBits(m.lightT) != r[a + 9]) {
            why[slot] = "arguments differ";
            return false;
         } else if (!sameState(m, ArcTerrainBridge.alphaRef, START, 0)) {
            why[slot] = "start state differs";
            return false;
         } else if (jobBatch != NameTagBatch.isActive()) {
            why[slot] = "name tag batch differs";
            return false;
         } else if (r[a + 2] - r[a + 1] > m.budget) {
            why[slot] = "instance budget";
            return false;
         } else {
            return true;
         }
      }
   }

   private static void merge(int slot) {
      EntityCapture m = EntityCapture.MAIN;
      int[] r = recs;
      int[] k = keys;
      int[] q = res;
      int a = at(slot);
      int i = q[a + 1];

      for (int end = q[a + 2]; i < end; i++) {
         m.commit(k[i * 3], k[i * 3 + 1], k[i * 3 + 2], r, i * 16);
      }

      replay(q[a + 3], q[a + 4]);
      String[] t = labText;
      float[] f = labF;
      int ix = q[a + 5];

      for (int end = q[a + 6]; ix < end; ix++) {
         int o = ix * 6;
         NameTagBatch.append(t[ix], f[o], f[o + 1], f[o + 2], f[o + 3], f[o + 4], f[o + 5]);
      }
   }

   static void close() {
      looping = false;
      if (window) {
         setStop(true);
         int f = frame;
         int spins = 0;

         while (finished() != f) {
            Thread.onSpinWait();
            if (++spins == 1048576) {
               spins = 0;
               if (!helperThread.isAlive()) {
                  fail("the helper thread ended");
                  return;
               }
            }
         }

         window = false;
         ParallelEntities.Lane l = lane;
         if (l != null) {
            ParallelEntities.C.helperNs = ParallelEntities.C.helperNs + l.helperNs;
         }

         if (LAYOUT && System.nanoTime() - ParallelEntities.C.layoutAt >= 10000000000L) {
            ParallelEntities.C.layoutAt = System.nanoTime();
            ParallelLayout.dump(
               Long.toString(System.currentTimeMillis()),
               "MAIN",
               EntityCapture.MAIN,
               "HELPER",
               EntityCapture.HELPER,
               "lane",
               l,
               "PE",
               ParallelEntities.class,
               "EC",
               EntityCapture.class,
               "CF",
               CaptureFast.class
            );
         }
      }
   }

   private static void fail(String reason) {
      failed = true;
      window = false;
      looping = false;
      AetherisClient.LOGGER.warn("[arc] parallel: off for this session ({})", reason);
   }

   private static void count(String reason) {
      long[] c = WHY.get(reason);
      if (c == null) {
         if (WHY.size() >= 64) {
            return;
         }

         WHY.put(reason, c = new long[1]);
      }

      c[0]++;
   }

   static void timed(C_53593123<?> render, long ns) {
      if (CPU_DIAG && window) {
         sampleCpu();
      }

      if (render == stand) {
         ParallelEntities.C.standNs += ns;
      } else {
         ParallelEntities.C.otherNs += ns;
      }
   }

   private static void sampleCpu() {
      if (done() >= listCount) {
         CPU_PAIRS[3]++;
      } else {
         int c = NativeCpu.currentProcessor();
         ParallelEntities.Lane l = lane;
         int h = l != null ? l.cpu : -1;
         if (c >= 0 && h >= 0) {
            CLIENT_CPUS[c & 63]++;
            HELPER_CPUS[h & 63]++;
            CPU_PAIRS[c == h ? 0 : (c >> 1 == h >> 1 ? 1 : 2)]++;
         }
      }
   }

   private static String cpus(long[] h) {
      StringBuilder b = new StringBuilder("{");

      for (int i = 0; i < h.length; i++) {
         if (h[i] != 0L) {
            b.append(b.length() > 1 ? ", " : "").append(i).append(": ").append(h[i]);
         }
      }

      return b.append('}').toString();
   }

   private static int[] pins(String v) {
      if (v != null && !v.isEmpty()) {
         String[] p = v.split(",");
         return new int[]{Integer.parseInt(p[0].trim()), Integer.parseInt(p[1].trim())};
      } else {
         return null;
      }
   }

   static void pair(boolean on) {
      abOn = on;
   }

   public static String finishRow() {
      String f = String.format(
         Locale.ROOT,
         ",%d,%d,%d,%d,%.1f,%.1f,%.1f,%.1f",
         ParallelEntities.C.jobs,
         ParallelEntities.C.stands,
         ParallelEntities.C.merged,
         ParallelEntities.C.fallbacks,
         ParallelEntities.C.waitNs / 1000.0,
         ParallelEntities.C.helperNs / 1000.0,
         ParallelEntities.C.standNs / 1000.0,
         ParallelEntities.C.otherNs / 1000.0
      );
      ParallelEntities.C.fallbacks = 0L;
      ParallelEntities.C.merged = 0L;
      ParallelEntities.C.stands = 0L;
      ParallelEntities.C.jobs = 0L;
      ParallelEntities.C.otherNs = 0L;
      ParallelEntities.C.standNs = 0L;
      ParallelEntities.C.helperNs = 0L;
      ParallelEntities.C.waitNs = 0L;
      if (++rows % 10 == 0) {
         AetherisClient.LOGGER.info(report());
      }

      return f;
   }

   public static String report() {
      StringBuilder b = new StringBuilder("[arc] parallel: left to the client: ");
      if (WHY.isEmpty()) {
         b.append("none");
      }

      WHY.entrySet()
         .stream()
         .sorted((a, c) -> Long.compare(c.getValue()[0], a.getValue()[0]))
         .limit(16L)
         .forEach(en -> b.append(en.getKey()).append(' ').append(en.getValue()[0]).append("; "));
      if (CHECK) {
         b.append(" check: ")
            .append(checks)
            .append(" stands, record diffs ")
            .append(checkRecordDiffs)
            .append(", end state diffs ")
            .append(checkStateDiffs)
            .append(", state call diffs ")
            .append(checkLogDiffs)
            .append(", name tag diffs ")
            .append(checkLabelDiffs)
            .append(", client aborts ")
            .append(checkClientAborts);
      }

      ParallelEntities.Lane ln = lane;
      if (ln != null && ln.opsIn > 0L) {
         b.append(" state calls kept for the client: ").append(ln.opsOut).append(" of ").append(ln.opsIn).append(';');
      }

      if (CPU_DIAG) {
         b.append(" processors while the helper works: same ")
            .append(CPU_PAIRS[0])
            .append(", SMT siblings ")
            .append(CPU_PAIRS[1])
            .append(", other cores ")
            .append(CPU_PAIRS[2])
            .append(" (helper done ")
            .append(CPU_PAIRS[3])
            .append("); client ")
            .append(cpus(CLIENT_CPUS))
            .append(", helper ")
            .append(cpus(HELPER_CPUS));
      }

      return b.toString();
   }

   private static boolean check(int slot, C_53593123<C_42232651> render, C_42232651 e, double x, double y, double z, float yaw, float pt) {
      EntityCapture m = EntityCapture.MAIN;
      int lab0 = NameTagBatch.size();
      clientLogLen = 0;
      sinkLen = -1;
      checkLogging = true;
      sinkOn = true;

      boolean recorded;
      try {
         recorded = m.run(render, e, x, y, z, yaw, pt);
      } finally {
         checkLogging = false;
         sinkOn = false;
      }

      checks++;
      if (!recorded) {
         checkClientAborts++;
         checkNote("the client aborted (" + m.abortReason + ") where the helper recorded", e);
         return false;
      } else {
         int ra = at(slot);
         int from = res[ra + 1];
         int n = res[ra + 2] - from;
         boolean same = n == sinkLen;

         for (int i = 0; same && i < n; i++) {
            int a = (from + i) * 3;
            same = keys[a] == sinkKeys[i * 3]
               && keys[a + 1] == sinkKeys[i * 3 + 1]
               && keys[a + 2] == sinkKeys[i * 3 + 2]
               && Arrays.equals(recs, (from + i) * 16, (from + i + 1) * 16, sinkRecs, i * 16, (i + 1) * 16);
         }

         if (!same) {
            checkRecordDiffs++;
            checkNote("records differ (helper " + n + ", client " + sinkLen + ")", e);
         }

         int labFrom0 = res[ra + 5];
         int nl = res[ra + 6] - labFrom0;
         boolean labels = NameTagBatch.size() - lab0 == nl;

         for (int i = 0; labels && i < nl; i++) {
            int o = (labFrom0 + i) * 6;
            labels = NameTagBatch.sameAs(lab0 + i, labText[labFrom0 + i], labF[o], labF[o + 1], labF[o + 2], labF[o + 3], labF[o + 4], labF[o + 5]);
         }

         if (!labels) {
            checkLabelDiffs++;
            checkNote("name tags differ (helper " + nl + ", client " + (NameTagBatch.size() - lab0) + ")", e);
         }

         state(m, ArcTerrainBridge.alphaRef, CHECK_STATE, 0);
         if (!Arrays.equals(CHECK_STATE, 0, 6, endState, slot * 6, slot * 6 + 6)) {
            checkStateDiffs++;
            checkNote("end state differs", e);
         }

         if (!Arrays.equals(clientLog, 0, clientLogLen, log, res[ra + 3], res[ra + 4])) {
            checkLogDiffs++;
            checkNote("state calls differ: helper " + opsText(log, res[ra + 3], res[ra + 4]) + " client " + opsText(clientLog, 0, clientLogLen), e);
         }

         return true;
      }
   }

   private static void checkNote(String what, C_42232651 e) {
      if (checkLogged < 16) {
         checkLogged++;
         AetherisClient.LOGGER.warn("[arc] parallel check: {} ({} '{}')", what, e.getClass().getSimpleName(), e.m_98997855());
      }
   }

   static void sink(InstanceGroups.Group[] sg, int n) {
      if (n > 256) {
         sinkLen = -2;
      } else {
         for (int i = 0; i < n; i++) {
            InstanceGroups.Group g = sg[i];
            int total = 0;
            int rank = 0;

            for (int k = 0; k < n; k++) {
               if (sg[k] == g) {
                  if (k < i) {
                     rank++;
                  }

                  total++;
               }
            }

            InstanceGroups.read(g, g.count - total + rank, sinkRecs, i * 16);
            sinkKeys[i * 3] = g.model;
            sinkKeys[i * 3 + 1] = g.texture;
            sinkKeys[i * 3 + 2] = g.flags;
         }

         sinkLen = n;
      }
   }

   private static void state(EntityCapture c, float alphaRef, int[] out, int at) {
      out[at] = (c.blend ? 1 : 0) | (c.depthMask ? 2 : 0) | (c.lighting ? 4 : 0) | (c.alphaTest ? 8 : 0) | (c.cull ? 16 : 0);
      out[at + 1] = c.activeTexture;
      out[at + 2] = c.blendSrc;
      out[at + 3] = c.blendDst;
      out[at + 4] = c.depthFunc;
      out[at + 5] = Float.floatToRawIntBits(alphaRef);
   }

   private static boolean sameState(EntityCapture c, float alphaRef, int[] s, int at) {
      int bits = (c.blend ? 1 : 0) | (c.depthMask ? 2 : 0) | (c.lighting ? 4 : 0) | (c.alphaTest ? 8 : 0) | (c.cull ? 16 : 0);
      return s[at] == bits
         && s[at + 1] == c.activeTexture
         && s[at + 2] == c.blendSrc
         && s[at + 3] == c.blendDst
         && s[at + 4] == c.depthFunc
         && s[at + 5] == Float.floatToRawIntBits(alphaRef);
   }

   private static void startState(EntityCapture h) {
      int[] s = START;
      h.blend = (s[0] & 1) != 0;
      h.depthMask = (s[0] & 2) != 0;
      h.lighting = (s[0] & 4) != 0;
      h.alphaTest = (s[0] & 8) != 0;
      h.cull = (s[0] & 16) != 0;
      h.activeTexture = s[1];
      h.blendSrc = s[2];
      h.blendDst = s[3];
      h.depthFunc = s[4];
      h.alphaRef = Float.intBitsToFloat(s[5]);
      h.budget = Integer.MAX_VALUE;
   }

   private static void helperMain() {
      lane = new ParallelEntities.Lane();
      EntityCapture.createHelper();
      if (PIN != null) {
         AetherisClient.LOGGER
            .info(
               "[arc] parallel: helper thread pinned to processor {} (previous mask {})", PIN[1], Long.toHexString(NativeCpu.setThreadAffinity(1L << PIN[1]))
            );
      }

      int last = 0;

      while (true) {
         int j = job;
         if (j == last) {
            LockSupport.park();
         } else {
            last = j;
            long t0 = System.nanoTime();

            try {
               work();
            } catch (Throwable var5) {
               AetherisClient.LOGGER.error("[arc] parallel: helper failed", var5);
            }

            lane.helperNs = System.nanoTime() - t0;
            setDone(Integer.MAX_VALUE);
            setFinished(j);
         }
      }
   }

   private static void work() {
      int n = listCount;
      if (SPIN_NS > 0L) {
         spin(n);
      } else {
         lane.recAt = 0;
         lane.logAt = 0;
         lane.labAt = 0;
         C_32974152[] l = list;

         for (int i = 0; i < n; i++) {
            if (stopped()) {
               for (int k = i; k < n; k++) {
                  res[at(k) + 0] = 0;
                  why[k] = "loop ended first";
               }

               return;
            }

            process(i, l[i]);
            setDone(i + 1);
         }
      }
   }

   private static void process(int i, C_32974152 e) {
      if (CPU_DIAG) {
         lane.cpu = NativeCpu.currentProcessor();
      }

      res[at(i) + 0] = 0;
      int rec0 = lane.recAt;
      int log0 = lane.logAt;
      int lab0 = lane.labAt;
      EntityCapture h = EntityCapture.HELPER;

      String reason;
      try {
         reason = exclude(e);
         if (reason == null) {
            reason = record(i, e, h);
         }
      } catch (HelperAbort var8) {
         h.forceStop();
         reason = h.abortReason != null ? h.abortReason : "GL or shared state";
      } catch (Throwable var9) {
         h.forceStop();
         reason = "helper: " + var9.getClass().getSimpleName();
      }

      if (reason != null) {
         why[i] = reason;
         lane.recAt = rec0;
         lane.logAt = log0;
         lane.labAt = lab0;
      }
   }

   private static String exclude(C_32974152 e) {
      if (e.f_41909716 == 0) {
         return "first frame";
      } else if (e.m_52552341()) {
         return "burning";
      } else if (e.f_03824457 == null && e.f_31600557 == null) {
         if (e.m_40164672()) {
            return "sneaking";
         } else if (e.m_43812093() > 0) {
            return "arrows";
         } else if (e.m_00786958() != null) {
            return "team";
         } else if (e.m_69151229() && !e.m_92789396(player)) {
            return "translucent";
         } else {
            for (int s = 0; s < 5; s++) {
               C_88708284 st = e.m_92665564(s);
               if (st != null) {
                  if (st.m_37020759()) {
                     return "glint";
                  }

                  if (st.m_23235460() == C_97448347.f_53685217 && st.m_85981349()) {
                     return "skull owner";
                  }
               }
            }

            return null;
         }
      } else {
         return "riding";
      }
   }

   private static String record(int i, C_32974152 e, EntityCapture h) {
      float pt = partialTicks;
      double d0 = e.f_09368719 + (e.f_78826675 - e.f_09368719) * pt;
      double d1 = e.f_93723721 + (e.f_31030949 - e.f_93723721) * pt;
      double d2 = e.f_84066837 + (e.f_97691941 - e.f_84066837) * pt;
      float yaw = e.f_74900774 + (e.f_80130373 - e.f_74900774) * pt;
      int b = e.m_81920515(pt);
      int j = b % 65536;
      int k = b / 65536;
      float ls = j / 1.0F;
      float lt = k / 1.0F;
      double x = d0 - renderX;
      double y = d1 - renderY;
      double z = d2 - renderZ;
      startState(h);
      h.lightS = ls;
      h.lightT = lt;
      lane.labLightX = ls;
      lane.labLightY = lt;
      int log0 = lane.logAt;
      int lab0 = lane.labAt;
      if (!h.run(StandCopies.renderer(), e, x, y, z, yaw, pt)) {
         return h.abortReason != null ? h.abortReason : "aborted";
      } else {
         int n = h.stagedCount();
         if ((lane.recAt + n) * 16 <= recs.length && (lane.recAt + n) * 3 <= keys.length) {
            h.copyStage(recs, lane.recAt * 16, keys, lane.recAt * 3);
            int[] r = res;
            int a = at(i);
            r[a + 1] = lane.recAt;
            lane.recAt += n;
            r[a + 2] = lane.recAt;
            if (!CHECK && !FULL_REPLAY) {
               lane.logAt = compact(log0, lane.logAt);
            }

            r[a + 3] = log0;
            r[a + 4] = lane.logAt;
            r[a + 5] = lab0;
            r[a + 6] = lane.labAt;
            putLong(r, a + 10, Double.doubleToRawLongBits(x));
            putLong(r, a + 12, Double.doubleToRawLongBits(y));
            putLong(r, a + 14, Double.doubleToRawLongBits(z));
            r[a + 7] = Float.floatToRawIntBits(yaw);
            r[a + 8] = Float.floatToRawIntBits(ls);
            r[a + 9] = Float.floatToRawIntBits(lt);
            if (CHECK) {
               state(h, h.alphaRef, endState, i * 6);
            }

            r[a + 0] = 1;
            return null;
         } else {
            grow = true;
            return "helper buffer";
         }
      }
   }

   public static boolean onHelper() {
      return window && Thread.currentThread() == helperThread;
   }

   public static boolean helperBatch() {
      return jobBatch;
   }

   public static boolean isHelper(Thread t) {
      return window && t == helperThread;
   }

   public static void refuse() {
      if (Thread.currentThread() == helperThread) {
         EntityCapture.HELPER.abort("GL call the helper does not log");
         throw HelperAbort.INSTANCE;
      }
   }

   public static void refuseShared(String reason) {
      if (Thread.currentThread() == helperThread) {
         EntityCapture.HELPER.abort(reason);
         throw HelperAbort.INSTANCE;
      }
   }

   public static void caught(Throwable t) {
      EntityCapture.HELPER.abort("exception in doRender: " + t.getClass().getSimpleName());
      throw HelperAbort.INSTANCE;
   }

   public static void bind(EntityCapture c, C_65241354 t) {
      if (t == null) {
         refuseShared("texture not loaded yet");
      }

      Class<?> k = t.getClass();
      if (k != C_45915694.class && k != C_83717615.class && k != C_66554568.class && k != C_75568734.class) {
         refuseShared("texture class " + k.getSimpleName());
      }

      int id = ((AbstractTextureParallelAccessor)t).aetheris$parGlId();
      if (id == -1 || c.activeTexture != 33984) {
         refuseShared("texture not uploaded or unit not 0");
      }

      c.bindTexture(id);
   }

   public static boolean label(C_32232284 rm, C_42232651 entity, String str, double x, double y, double z, int maxDistance) {
      double d = entity.m_10588239(rm.f_95552023);
      if (d > maxDistance * maxDistance) {
         return true;
      } else {
         int i = lane.labAt;
         if (i >= labText.length || (i + 1) * 6 > labF.length) {
            grow = true;
            refuseShared("helper buffer");
         }

         labText[i] = str;
         float[] f = labF;
         int o = i * 6;
         f[o] = (float)x + 0.0F;
         f[o + 1] = (float)y + entity.f_80245663 + 0.5F;
         f[o + 2] = (float)z;
         f[o + 3] = lane.labLightX;
         f[o + 4] = lane.labLightY;
         f[o + 5] = (float)d;
         lane.labAt = i + 1;
         return true;
      }
   }

   public static C_29751036 skullRenderer() {
      return Thread.currentThread() == helperThread ? StandCopies.skull() : C_29751036.f_94471882;
   }

   private static void spin(int n) {
      for (int k = 0; k < n; k++) {
         res[at(k) + 0] = 0;
         why[k] = "spin (diagnostic)";
      }

      setDone(Integer.MAX_VALUE);
      long t0 = System.nanoTime();
      long x = t0 | 1L;
      ParallelEntities.Lane ln = lane;
      String var6 = SPIN_KIND;
      byte var7 = -1;
      switch (var6.hashCode()) {
         case 3274:
            if (var6.equals("fp")) {
               var7 = 2;
            }
            break;
         case 107989:
            if (var6.equals("mem")) {
               var7 = 0;
            }
            break;
         case 92906293:
            if (var6.equals("alloc")) {
               var7 = 1;
            }
      }

      label112: {
         switch (var7) {
            case 0:
               long[] m = ln.spinMem;
               if (m == null) {
                  m = ln.spinMem = new long[65536];
               }

               int i = 0;

               while (true) {
                  for (int k = 0; k < 256; k++) {
                     long v = m[i] + x;
                     m[i] = v;
                     x ^= v;
                     i = i + 1 & 65535;
                  }

                  if (System.nanoTime() - t0 >= SPIN_NS || stopped()) {
                     break label112;
                  }
               }
            case 1:
               Object[] r = ln.spinRing;
               if (r == null) {
                  r = ln.spinRing = new Object[64];
               }

               for (int k = 0; k < 1400; k++) {
                  int[] o = new int[]{k, 0};
                  r[k & 63] = o;
               }

               while (true) {
                  for (int k = 0; k < 256; k++) {
                     x ^= x << 13;
                     x ^= x >>> 7;
                     x ^= x << 17;
                  }

                  if (System.nanoTime() - t0 >= SPIN_NS || stopped()) {
                     break label112;
                  }
               }
            case 2:
               double a = 1.0;
               double b = 0.0;
               double c = 0.0;
               double d = 0.0;
               double e = 1.0;
               double f = 0.0;
               double g = 0.0;
               double h = 0.0;
               double j = 1.0;
               double cs = Math.cos(0.001);
               double sn = Math.sin(0.001);

               do {
                  for (int k = 0; k < 256; k++) {
                     double a2 = a * cs - b * sn;
                     double b2 = a * sn + b * cs;
                     double d2 = d * cs - e * sn;
                     double e2 = d * sn + e * cs;
                     double g2 = g * cs - h * sn;
                     double h2 = g * sn + h * cs;
                     double c2 = c * cs + j * sn;
                     double j2 = j * cs - c * sn;
                     a = a2;
                     b = b2;
                     d = d2;
                     e = e2;
                     g = g2;
                     h = h2;
                     c = c2;
                     j = j2;
                     f = f * 0.5 + a2 * e2;
                  }
               } while (System.nanoTime() - t0 < SPIN_NS && !stopped());

               x += Double.doubleToRawLongBits(a + b + c + d + e + f + g + h + j);
               break label112;
         }

         do {
            for (int k = 0; k < 256; k++) {
               x ^= x << 13;
               x ^= x >>> 7;
               x ^= x << 17;
            }
         } while (System.nanoTime() - t0 < SPIN_NS && !stopped());
      }

      ln.spinSink += x;
   }

   private static int key(int op, int a, int unit) {
      return switch (op) {
         case 1, 2 -> 0;
         case 3 -> 1;
         case 4, 5 -> 2;
         case 6, 7 -> a >= 0 && a < 8 ? 3 + a : -1;
         case 8, 9 -> 11;
         case 10 -> 12;
         case 11, 12 -> 13;
         case 13 -> 14;
         case 14 -> 15;
         case 15, 16 -> 16;
         case 17, 18 -> 17;
         case 19, 20 -> 18;
         case 21, 22 -> 19;
         case 23 -> 20;
         case 24, 25 -> 21;
         case 26 -> 22;
         case 27 -> 45;
         case 28, 29 -> 23 + unit;
         case 30 -> 31 + unit;
         case 31, 32 -> 39;
         case 33 -> 40;
         case 34, 35 -> 41;
         case 36 -> 42;
         case 37, 38 -> 43;
         case 39 -> 44;
         default -> -1;
      };
   }

   private static boolean atStart(int op, int[] l, int i) {
      int bits = START[0];

      return switch (op) {
         case 1 -> (bits & 8) == 0;
         case 2 -> (bits & 8) != 0;
         default -> false;
         case 4 -> (bits & 4) != 0;
         case 5 -> (bits & 4) == 0;
         case 13 -> l[i + 1] == START[4];
         case 14 -> l[i + 1] != 0 == ((bits & 2) != 0);
         case 15 -> (bits & 1) == 0;
         case 16 -> (bits & 1) != 0;
         case 21 -> (bits & 16) != 0;
         case 22 -> (bits & 16) == 0;
      };
   }

   private static int compact(int from, int to) {
      int[] l = log;
      ParallelEntities.Lane ln = lane;
      int[] last = ln.last;
      int[] seen = ln.lastStamp;
      int s = ++ln.stamp;
      int start = START[1] - 33984;
      int unit = start;
      boolean blendAtStart = true;
      int calls = 0;

      for (int i = from; i < to; i += 1 + OP_ARGS[l[i]]) {
         int op = l[i];
         if (op == 27) {
            unit = l[i + 1] - 33984;
         }

         if (unit < 0 || unit > 7) {
            return to;
         }

         int k = key(op, OP_ARGS[op] > 0 ? l[i + 1] : 0, unit);
         if (k < 0) {
            return to;
         }

         if (k == 17 && (op != 17 || l[i + 1] != START[2] || l[i + 2] != START[3])) {
            blendAtStart = false;
         }

         last[k] = i;
         seen[k] = s;
         calls++;
      }

      int[] out = ln.out;
      if (out.length < to - from) {
         out = ln.out = new int[Math.max(to - from, out.length * 2)];
      }

      int w = 0;
      int kept = 0;
      int cur = start;
      unit = start;

      for (int i = from; i < to; i += 1 + OP_ARGS[l[i]]) {
         int opx = l[i];
         int n = OP_ARGS[opx];
         if (opx == 27) {
            unit = l[i + 1] - 33984;
         } else {
            int kx = key(opx, n > 0 ? l[i + 1] : 0, unit);
            if (kx == 17 ? !blendAtStart : last[kx] == i && !atStart(opx, l, i)) {
               if ((opx == 28 || opx == 29 || opx == 30) && cur != unit) {
                  out[w] = 27;
                  out[w + 1] = 33984 + unit;
                  w += 2;
                  cur = unit;
                  kept++;
               }

               System.arraycopy(l, i, out, w, 1 + n);
               w += 1 + n;
               kept++;
            }
         }
      }

      if (cur != unit) {
         out[w] = 27;
         out[w + 1] = 33984 + unit;
         w += 2;
         kept++;
      }

      System.arraycopy(out, 0, l, from, w);
      ln.opsIn += calls;
      ln.opsOut += kept;
      return from + w;
   }

   public static boolean op0(int op) {
      if (Thread.currentThread() != helperThread) {
         if (CHECK && checkLogging) {
            clientOp(op, 0, 0, 0, 0, 0);
         }

         return false;
      } else {
         track(op, 0, 0, 0, 0);
         put(op, 0, 0, 0, 0, 0);
         return true;
      }
   }

   public static boolean op1(int op, int a) {
      if (Thread.currentThread() != helperThread) {
         if (CHECK && checkLogging) {
            clientOp(op, 1, a, 0, 0, 0);
         }

         return false;
      } else {
         track(op, a, 0, 0, 0);
         put(op, 1, a, 0, 0, 0);
         return true;
      }
   }

   public static boolean op2(int op, int a, int b) {
      if (Thread.currentThread() != helperThread) {
         if (CHECK && checkLogging) {
            clientOp(op, 2, a, b, 0, 0);
         }

         return false;
      } else {
         track(op, a, b, 0, 0);
         put(op, 2, a, b, 0, 0);
         return true;
      }
   }

   public static boolean op3(int op, int a, int b, int c) {
      if (Thread.currentThread() != helperThread) {
         if (CHECK && checkLogging) {
            clientOp(op, 3, a, b, c, 0);
         }

         return false;
      } else {
         track(op, a, b, c, 0);
         put(op, 3, a, b, c, 0);
         return true;
      }
   }

   public static boolean op4(int op, int a, int b, int c, int d) {
      if (Thread.currentThread() != helperThread) {
         if (CHECK && checkLogging) {
            clientOp(op, 4, a, b, c, d);
         }

         return false;
      } else {
         track(op, a, b, c, d);
         put(op, 4, a, b, c, d);
         return true;
      }
   }

   private static void put(int op, int n, int a, int b, int c, int d) {
      int i = lane.logAt;
      int[] l = log;
      if (i + 1 + n > l.length) {
         grow = true;
         refuseShared("helper buffer");
      }

      l[i] = op;
      if (n > 0) {
         l[i + 1] = a;
         if (n > 1) {
            l[i + 2] = b;
            if (n > 2) {
               l[i + 3] = c;
               if (n > 3) {
                  l[i + 4] = d;
               }
            }
         }
      }

      lane.logAt = i + 1 + n;
   }

   private static void clientOp(int op, int n, int a, int b, int c, int d) {
      if (op == 38) {
         skipColor4 = true;
      } else if (op == 37 && skipColor4) {
         skipColor4 = false;
         return;
      }

      int i = clientLogLen;
      if (i + 5 > clientLog.length) {
         clientLog = Arrays.copyOf(clientLog, clientLog.length * 2);
      }

      int[] l = clientLog;
      l[i] = op;
      l[i + 1] = a;
      l[i + 2] = b;
      l[i + 3] = c;
      l[i + 4] = d;
      clientLogLen = i + 1 + n;
   }

   private static void track(int op, int a, int b, int c, int d) {
      EntityCapture h = EntityCapture.HELPER;
      switch (op) {
         case 1:
            h.alphaTest = false;
            break;
         case 2:
            h.alphaTest = true;
            break;
         case 3:
            h.alphaRef = Float.intBitsToFloat(b);
            break;
         case 4:
            h.lighting = true;
            break;
         case 5:
            h.lighting = false;
         case 6:
         case 7:
         case 8:
         case 9:
         case 10:
         case 11:
         case 12:
         case 19:
         case 20:
         case 23:
         case 24:
         case 25:
         case 26:
         case 28:
         case 31:
         case 32:
         case 33:
         case 34:
         case 35:
         case 36:
         default:
            break;
         case 13:
            h.depthFunc = a;
            break;
         case 14:
            h.depthMask = a != 0;
            break;
         case 15:
            h.blend = false;
            break;
         case 16:
            h.blend = true;
            break;
         case 17:
         case 18:
            h.blendSrc = a;
            h.blendDst = b;
            break;
         case 21:
            h.cull = true;
            break;
         case 22:
            h.cull = false;
            break;
         case 27:
            h.activeTexture = a;
            break;
         case 29:
            if (h.capturing) {
               h.abort("texturing or lightmap off");
            }
            break;
         case 30:
            if (h.capturing && h.activeTexture == 33984) {
               h.bindTexture(a);
            }
            break;
         case 37:
            if (h.capturing) {
               h.color(Float.intBitsToFloat(a), Float.intBitsToFloat(b), Float.intBitsToFloat(c), Float.intBitsToFloat(d));
            }
            break;
         case 38:
            if (h.capturing) {
               h.color(Float.intBitsToFloat(a), Float.intBitsToFloat(b), Float.intBitsToFloat(c), 1.0F);
            }
      }
   }

   private static void replay(int from, int to) {
      int[] l = log;
      int i = from;

      while (i < to) {
         int op = l[i];
         int a = l[i + Math.min(1, OP_ARGS[op])];
         switch (op) {
            case 1:
               C_37925375.m_34926523();
               break;
            case 2:
               C_37925375.m_65692258();
               break;
            case 3:
               C_37925375.m_65380947(a, Float.intBitsToFloat(l[i + 2]));
               break;
            case 4:
               C_37925375.m_58735801();
               break;
            case 5:
               C_37925375.m_04437956();
               break;
            case 6:
               C_37925375.m_39744458(a);
               break;
            case 7:
               C_37925375.m_33324377(a);
               break;
            case 8:
               C_37925375.m_60522809();
               break;
            case 9:
               C_37925375.m_71790378();
               break;
            case 10:
               C_37925375.m_36138394(a, l[i + 2]);
               break;
            case 11:
               C_37925375.m_21251773();
               break;
            case 12:
               C_37925375.m_62426402();
               break;
            case 13:
               C_37925375.m_85656715(a);
               break;
            case 14:
               C_37925375.m_94091499(a != 0);
               break;
            case 15:
               C_37925375.m_72824863();
               break;
            case 16:
               C_37925375.m_94088189();
               break;
            case 17:
               C_37925375.m_12614319(a, l[i + 2]);
               break;
            case 18:
               C_37925375.m_55656894(a, l[i + 2], l[i + 3], l[i + 4]);
               break;
            case 19:
               C_37925375.m_95177463();
               break;
            case 20:
               C_37925375.m_31619385();
               break;
            case 21:
               C_37925375.m_15324905();
               break;
            case 22:
               C_37925375.m_96682108();
               break;
            case 23:
               C_37925375.m_87800947(a);
               break;
            case 24:
               C_37925375.m_23346504();
               break;
            case 25:
               C_37925375.m_78776460();
               break;
            case 26:
               C_37925375.m_46775712(Float.intBitsToFloat(a), Float.intBitsToFloat(l[i + 2]));
               break;
            case 27:
               C_37925375.m_79158255(a);
               break;
            case 28:
               C_37925375.m_33736929();
               break;
            case 29:
               C_37925375.m_52015173();
               break;
            case 30:
               C_37925375.m_20466433(a);
               break;
            case 31:
               C_37925375.m_48861109();
               break;
            case 32:
               C_37925375.m_94175814();
               break;
            case 33:
               C_37925375.m_10475227(a);
               break;
            case 34:
               C_37925375.m_64123799();
               break;
            case 35:
               C_37925375.m_73776498();
               break;
            case 36:
               C_37925375.m_61633217(a != 0, l[i + 2] != 0, l[i + 3] != 0, l[i + 4] != 0);
               break;
            case 37:
               C_37925375.m_64365553(Float.intBitsToFloat(a), Float.intBitsToFloat(l[i + 2]), Float.intBitsToFloat(l[i + 3]), Float.intBitsToFloat(l[i + 4]));
               break;
            case 38:
               C_37925375.m_38257475(Float.intBitsToFloat(a), Float.intBitsToFloat(l[i + 2]), Float.intBitsToFloat(l[i + 3]));
               break;
            case 39:
               C_37925375.m_46595713();
               break;
            default:
               throw new IllegalStateException("parallel: unknown state call " + op);
         }

         i += 1 + OP_ARGS[op];
      }
   }

   private static String opsText(int[] l, int from, int to) {
      StringBuilder b = new StringBuilder("[");
      int i = from;

      while (i < to && b.length() < 400) {
         int op = l[i];
         if (op <= 0 || op >= OP_NAMES.length) {
            b.append('?').append(op);
            break;
         }

         b.append(OP_NAMES[op]);

         for (int k = 0; k < OP_ARGS[op]; k++) {
            b.append(k == 0 ? "(" : ",").append(l[i + 1 + k]);
         }

         b.append(OP_ARGS[op] > 0 ? ") " : " ");
         i += 1 + OP_ARGS[op];
      }

      return b.append(']').toString();
   }

   static {
      WorldEnd.onLeave(ParallelEntities::worldLeft);
   }

   private static final class C {
      static int seenCount;
      static int knownDone;
      static long jobs;
      static long stands;
      static long merged;
      static long fallbacks;
      static long waitNs;
      static long helperNs;
      static long standNs;
      static long otherNs;
      static long layoutAt;
   }

   private static final class Lane {
      int recAt;
      int logAt;
      int labAt;
      float labLightX;
      float labLightY;
      long helperNs;
      volatile int cpu = -1;
      final int[] last = new int[46];
      final int[] lastStamp = new int[46];
      int stamp;
      int[] out = new int[256];
      long opsIn;
      long opsOut;
      long spinSink;
      long[] spinMem;
      Object[] spinRing;
   }

   public interface Slot {
      int aetheris$parFrame();

      int aetheris$parSlot();

      void aetheris$setPar(int var1, int var2);
   }
}
