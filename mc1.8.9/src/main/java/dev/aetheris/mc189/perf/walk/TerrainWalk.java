package dev.aetheris.mc189.perf.walk;

import dev.aetheris.mc189.WorldEnd;
import dev.aetheris.mc189.perf.PerfConfig;
import java.lang.ref.WeakReference;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.unmapped.C_26019040;
import net.minecraft.unmapped.C_28786548;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_68333747;
import net.minecraft.unmapped.C_78125257;

public final class TerrainWalk {
   private static final double INTERVAL_FACTOR = Math.max(0.0, PerfConfig.number("aetheris.terrainwalk.intervalFactor", 15.0));
   private static final long MAX_INTERVAL_NS = (long)(Math.max(0.0, PerfConfig.number("aetheris.terrainwalk.maxIntervalMs", 100.0)) * 1000000.0);
   public static final boolean AB = Boolean.getBoolean("aetheris.diag.walkAB");
   public static final boolean PARTS = Boolean.getBoolean("aetheris.diag.walkCheckParts");
   public static final boolean COUNT = AB || PARTS || Boolean.getBoolean("aetheris.diag.walkCount");
   public static final int P_ENTITY = 0;
   public static final int P_CHUNK = 1;
   public static final int P_KEY = 2;
   public static final int P_WHY = 3;
   public static final int P_PLANES = 4;
   public static final int P_RULE = 5;
   public static final int P_WARM = 6;
   public static final int P_TIMER = 7;
   private static final long[] rowPart = new long[8];
   private static long partMark;
   private static long probeSink;
   private static boolean unasked = !AB && PerfConfig.bool("aetheris.terrainwalk.unasked", true);
   private static int abRow;
   private static long rowWalks;
   private static long rowUnasked;
   private static final long[] rowUnaskedWhy = new long[4];
   private static long rowWalkNanos;
   private static long rowCheckNanos;
   private static long rowCheckSlow;
   private static long rowCheckSlowNanos;
   private static long rowListBuilds;
   private static long rowListBuildNanos;
   private static long rowListScans;
   private static long rowListScanNanos;
   private static final long STILL_NS = (long)(Math.max(0.0, PerfConfig.number("aetheris.terrainwalk.stillMs", 50.0)) * 1000000.0);
   private static final long DRIFT_INTERVAL_NS = driftInterval(PerfConfig.number("aetheris.terrainwalk.driftIntervalMs", 0.0));
   private static final C_28786548[] FACES = C_28786548.values();
   private static final int W_FORCE = 1;
   private static final int W_SPECTATOR = 2;
   private static final int W_NO_PLANES = 4;
   private static final int W_LIST = 8;
   private static final int W_CAMERA_SECTION = 16;
   private static final int W_CAMERA_NEEDS_BUILD = 32;
   private static final int W_CAMERA_REBUILT = 64;
   private static final int W_DROPPED = 128;
   private static final int W_CAMERA = 256;
   private static final int W_PLANES = 512;
   private static final int W_FACES = 1024;
   private static final int W_OWED = 2048;
   private static final int W_UNASKED = 4096;
   private static final int W_STILL = 8192;
   private static final int CAMERA_DRIFT = 784;
   private static final int UNASKED_CHANGE = 913;
   public static final double[] KEY = new double[24];
   private static final AtomicBoolean DROPPED = new AtomicBoolean(true);
   private static final AtomicBoolean FACES_CHANGED = new AtomicBoolean(false);
   private static volatile boolean force = true;
   private static boolean owed;
   private static boolean unaskedPending;
   private static long unaskedWalks;
   private static long intervalNanos;
   static boolean refill = PerfConfig.bool("aetheris.terrainwalk.refill", false);
   private static final long REFILL_STILL_NS = 1000000000L;
   private static boolean refilling;
   private static WeakReference<Object> lastWorld = new WeakReference<>(null);
   private static int refillSections;
   private static long refillGrownNanos;
   private static long walkStartNanos;
   private static final double[] lastKey = new double[KEY.length];
   private static final double[] prevKey = new double[KEY.length];
   private static final float[] prevPlanes = new float[24];
   private static C_68333747 prevCameraChunk;
   private static boolean prevIsLast = true;
   private static long lastMoveNanos;
   private static final float[] lastPlanes = new float[24];
   private static volatile C_68333747 lastCameraChunk;
   private static C_78125257 lastCameraCompiled;
   private static Object lastInfos;
   private static long lastWalkNanos;
   private static long walks;
   private static long skips;
   private static final int RECENT = 12;
   private static final long[] recentNanos = new long[12];
   private static final int[] recentWhy = new int[12];
   private static final int[] recentSections = new int[12];
   private static final int[] recentCamera = new int[72];
   private static long recentAt;
   private static long idleWithChange;

   private TerrainWalk() {
   }

   private static void worldLeft() {
      prevCameraChunk = null;
      prevIsLast = true;
      lastCameraChunk = null;
      lastCameraCompiled = null;
      lastInfos = null;
      force = true;
   }

   public static void force() {
      force = true;
   }

   public static int faceChange(C_78125257 old, C_78125257 neu) {
      if (old == neu) {
         return 0;
      } else if (neu == C_78125257.f_72200739) {
         return 2;
      } else if (old == C_78125257.f_72200739) {
         return 1;
      } else {
         for (C_28786548 from : FACES) {
            for (C_28786548 to : FACES) {
               if (old.m_81942393(from, to) != neu.m_81942393(from, to)) {
                  return 1;
               }
            }
         }

         return 0;
      }
   }

   public static void changed(int kind) {
      if (kind == 1) {
         FACES_CHANGED.set(true);
      } else if (kind == 2) {
         DROPPED.set(true);
      }
   }

   public static void marked(C_68333747 rc) {
      if (rc == lastCameraChunk) {
         force = true;
      }
   }

   public static String recent() {
      long now = System.nanoTime();
      StringBuilder b = new StringBuilder("walks");

      for (int i = 1; i <= Math.min(12L, recentAt); i++) {
         int r = (int)((recentAt - i) % 12L);
         b.append(i == 1 ? " " : "; ")
            .append((now - recentNanos[r]) / 1000000L)
            .append(" ms ago why ")
            .append(Integer.toHexString(recentWhy[r]))
            .append(' ')
            .append(recentSections[r])
            .append(" sections");
         if (recentCamera[r * 6] != Integer.MIN_VALUE) {
            b.append(" camera ")
               .append(recentCamera[r * 6])
               .append(',')
               .append(recentCamera[r * 6 + 1])
               .append(',')
               .append(recentCamera[r * 6 + 2])
               .append(" section ")
               .append(recentCamera[r * 6 + 3])
               .append(',')
               .append(recentCamera[r * 6 + 4])
               .append(',')
               .append(recentCamera[r * 6 + 5]);
         }
      }

      return b.append("; idle frames with a face change ")
         .append(idleWithChange)
         .append(", unasked walks ")
         .append(unaskedWalks)
         .append(", skips ")
         .append(skips)
         .toString();
   }

   public static boolean walkOwed() {
      return owed;
   }

   public static boolean changePending() {
      return unaskedPending || buildsChanged() || WideWalk.holds(lastInfos);
   }

   public static boolean buildsChanged() {
      return owed || FACES_CHANGED.get() || DROPPED.get();
   }

   public static double[] lastInputs() {
      double[] out = new double[lastKey.length + lastPlanes.length + 1];
      System.arraycopy(lastKey, 0, out, 0, lastKey.length);

      for (int i = 0; i < lastPlanes.length; i++) {
         out[lastKey.length + i] = lastPlanes[i];
      }

      out[out.length - 1] = System.identityHashCode(lastCameraChunk);
      return out;
   }

   public static String inputsDiffer(double[] a, double[] b) {
      StringBuilder sb = new StringBuilder();
      String[] names = new String[]{"camera", "entity", "view", "frustum"};
      int[][] ranges = new int[][]{{0, 6}, {6, 12}, {12, 15}, {15, 18}};

      for (int g = 0; g < names.length; g++) {
         for (int i = ranges[g][0]; i < ranges[g][1]; i++) {
            if (Double.doubleToLongBits(a[i]) != Double.doubleToLongBits(b[i])) {
               sb.append(sb.length() == 0 ? "" : " ").append(names[g]);
               break;
            }
         }
      }

      int k = lastKey.length;

      for (int ix = 0; ix < lastPlanes.length; ix++) {
         if (Double.doubleToLongBits(a[k + ix]) != Double.doubleToLongBits(b[k + ix])) {
            sb.append(sb.length() == 0 ? "" : " ").append("planes");
            break;
         }
      }

      if (a[a.length - 1] != b[b.length - 1]) {
         sb.append(sb.length() == 0 ? "" : " ").append("section");
      }

      return sb.toString();
   }

   public static boolean mustWalk(boolean asked, Object renderInfos, C_68333747 cameraChunk, C_26019040 planes, boolean spectator, boolean idle) {
      long now = System.nanoTime();
      boolean wasOwed = owed;
      int why = (force ? 1 : 0)
         | (spectator ? 2 : 0)
         | (planes == null ? 4 : 0)
         | (renderInfos != lastInfos ? 8 : 0)
         | (cameraChunk != lastCameraChunk ? 16 : 0)
         | (cameraChunk != null && cameraChunk.m_34795040() ? 32 : 0)
         | (cameraChunk != null && cameraChunk.m_06437328() != lastCameraCompiled ? 64 : 0)
         | (DROPPED.get() ? 128 : 0)
         | (!Arrays.equals(KEY, lastKey) ? 256 : 0);
      if (PARTS) {
         part(3);
      }

      if (planes != null && (why & 272) == 0 && !samePlanes(planes)) {
         why |= 512;
      }

      if (PARTS) {
         part(4);
      }

      boolean drift = (why & 784) != 0;
      boolean sameAsPrevious = prevIsLast ? !drift : drift && sameAsPrevious(cameraChunk, planes);
      if (!sameAsPrevious) {
         lastMoveNanos = now;
      }

      if (WideWalk.ON && planes != null && drift && !sameAsPrevious) {
         WideWalk.look(planes, KEY, now);
      }

      int kind = 0;
      boolean must;
      if (WideWalk.holds(renderInfos)) {
         unaskedPending = false;
         boolean still = sameAsPrevious && now - lastMoveNanos >= STILL_NS;
         if ((why & -769) == 0 && (!drift || WideWalk.covers(KEY, lastKey))) {
            if (WideWalk.ends(still)) {
               must = true;
               why |= 8192;
            } else {
               boolean faces = owed || FACES_CHANGED.get();
               must = faces && now - lastWalkNanos >= intervalNanos;
               owed = faces && !must;
               why = must ? 1024 : 0;
            }
         } else {
            must = true;
         }
      } else if (asked) {
         unaskedPending = false;
         must = why != 0;
         if (!must && FACES_CHANGED.get()) {
            must = idle || now - lastWalkNanos >= intervalNanos;
            owed = !must;
            why = must ? 1024 : 0;
         }
      } else {
         long since = now - lastWalkNanos;
         boolean faces = owed || FACES_CHANGED.get();
         int change = why & 913;
         if (faces && !owed) {
            idleWithChange++;
         }

         if (!unasked) {
            must = owed && (idle || since >= intervalNanos);
            why = must ? 1024 : 0;
         } else if (!faces && (change & -785) == 0 || !idle && since < intervalNanos) {
            if (change == 0) {
               must = false;
            } else {
               boolean still = sameAsPrevious && now - lastMoveNanos >= STILL_NS;
               must = since >= (still ? intervalNanos : DRIFT_INTERVAL_NS);
               why = must ? change | 4096 : 0;
               kind = still ? 2 : 3;
            }
         } else {
            must = true;
            why = change | (faces ? 1024 : 0) | 4096;
            kind = faces ? 0 : 1;
         }

         unaskedPending = !must && unasked && change != 0;
         if (must && !owed) {
            unaskedWalks++;
            rowUnasked++;
            rowUnaskedWhy[kind]++;
         }
      }

      if (!must && drift) {
         keepPrevious(cameraChunk, planes);
      } else {
         prevIsLast = true;
      }

      if (!must) {
         skips++;
         return false;
      } else {
         unaskedPending = false;
         int r = (int)(recentAt % 12L);
         recentNanos[r] = now;
         recentWhy[r] = why | (wasOwed ? 2048 : 0);
         recentSections[r] = -1;
         if (cameraChunk != null) {
            C_32594356 p = cameraChunk.m_08421318();
            recentCamera[r * 6] = (int)Math.floor(KEY[0]);
            recentCamera[r * 6 + 1] = (int)Math.floor(KEY[3]);
            recentCamera[r * 6 + 2] = (int)Math.floor(KEY[2]);
            recentCamera[r * 6 + 3] = p.m_32364273();
            recentCamera[r * 6 + 4] = p.m_62825721();
            recentCamera[r * 6 + 5] = p.m_23514936();
         } else {
            Arrays.fill(recentCamera, r * 6, r * 6 + 6, Integer.MIN_VALUE);
         }

         recentAt++;
         force = false;
         owed = false;
         DROPPED.set(false);
         FACES_CHANGED.set(false);
         lastWalkNanos = now;
         walkStartNanos = now;
         lastCameraChunk = cameraChunk;
         lastCameraCompiled = cameraChunk == null ? null : cameraChunk.m_06437328();
         System.arraycopy(KEY, 0, lastKey, 0, KEY.length);
         if (planes != null) {
            for (int i = 0; i < 6; i++) {
               System.arraycopy(planes.f_03140324[i], 0, lastPlanes, i * 4, 4);
            }
         }

         walks++;
         rowWalks++;
         return true;
      }
   }

   public static boolean moving() {
      return System.nanoTime() - lastMoveNanos < STILL_NS;
   }

   public static void partStart(long start) {
      partMark = start;
   }

   public static void part(int i) {
      long t = System.nanoTime();
      rowPart[i] = rowPart[i] + (t - partMark);
      partMark = t;
   }

   public static void probe(C_68333747 cameraChunk, C_26019040 planes, double read) {
      int why = (cameraChunk != null && cameraChunk.m_34795040() ? 1 : 0)
         | (cameraChunk != null && cameraChunk.m_06437328() != lastCameraCompiled ? 2 : 0)
         | (DROPPED.get() ? 4 : 0)
         | (FACES_CHANGED.get() ? 8 : 0)
         | (!Arrays.equals(KEY, lastKey) ? 16 : 0)
         | (planes != null && !samePlanes(planes) ? 32 : 0);
      probeSink += why + (long)read;
      part(6);
      long a = System.nanoTime();
      rowPart[7] = rowPart[7] + (System.nanoTime() - a);
   }

   public static boolean skipUnasked() {
      return !unasked && (!owed || System.nanoTime() - lastWalkNanos < intervalNanos);
   }

   public static void reloaded(Object world) {
      force();
      refilling = refill && world != null && world == lastWorld.get();
      lastWorld = new WeakReference<>(world);
      refillSections = 0;
      refillGrownNanos = System.nanoTime();
   }

   public static boolean refilling() {
      if (refilling && System.nanoTime() - refillGrownNanos > 1000000000L) {
         refilling = false;
      }

      return refilling;
   }

   public static void checked(long start) {
      long d = System.nanoTime() - start;
      rowCheckNanos += d;
      if (d > 5000L) {
         rowCheckSlow++;
         rowCheckSlowNanos += d;
      }
   }

   public static void listCost(boolean scan, long start) {
      long d = System.nanoTime() - start;
      if (scan) {
         rowListScans++;
         rowListScanNanos += d;
      } else {
         rowListBuilds++;
         rowListBuildNanos += d;
      }
   }

   public static String finishRow() {
      String f = ","
         + (unasked ? 1 : 0)
         + ","
         + rowWalks
         + ","
         + rowUnasked
         + ","
         + rowUnaskedWhy[0]
         + ","
         + rowUnaskedWhy[1]
         + ","
         + rowUnaskedWhy[2]
         + ","
         + rowUnaskedWhy[3]
         + ","
         + rowWalkNanos / 1000L
         + ","
         + rowCheckNanos / 1000L
         + ","
         + rowCheckSlow
         + ","
         + rowCheckSlowNanos / 1000L
         + ","
         + rowListBuilds
         + ","
         + rowListBuildNanos / 1000L
         + ","
         + rowListScans
         + ","
         + rowListScanNanos / 1000L;
      if (PARTS) {
         StringBuilder b = new StringBuilder(f);

         for (int i = 0; i < rowPart.length; i++) {
            b.append(',').append(rowPart[i] / 1000L);
         }

         b.append(',').append(probeSink & 1L);
         f = b.toString();
         Arrays.fill(rowPart, 0L);
      }

      rowWalks = 0L;
      rowUnasked = 0L;
      Arrays.fill(rowUnaskedWhy, 0L);
      rowWalkNanos = 0L;
      rowCheckNanos = 0L;
      rowCheckSlow = 0L;
      rowCheckSlowNanos = 0L;
      rowListBuilds = 0L;
      rowListBuildNanos = 0L;
      rowListScans = 0L;
      rowListScanNanos = 0L;
      if (AB) {
         abRow = abRow + 1 & 7;
         unasked = (150 & 1 << abRow) != 0;
         unaskedPending = false;
         prevIsLast = true;
         lastMoveNanos = System.nanoTime();
      }

      return f;
   }

   public static void walked(Object renderInfos) {
      if (walkStartNanos != 0L) {
         if (recentAt > 0L && renderInfos instanceof List) {
            recentSections[(int)((recentAt - 1L) % 12L)] = ((List)renderInfos).size();
         }

         long d = System.nanoTime() - walkStartNanos;
         walkStartNanos = 0L;
         rowWalkNanos += d;
         intervalNanos = Math.min(MAX_INTERVAL_NS, (long)(d * INTERVAL_FACTOR));
         if (refilling && renderInfos instanceof List) {
            int size = ((List)renderInfos).size();
            if (size > refillSections) {
               refillSections = size;
               refillGrownNanos = System.nanoTime();
            }
         }
      }

      lastInfos = renderInfos;
   }

   private static long driftInterval(double ms) {
      return ms > 0.0 ? (long)(ms * 1000000.0) : Long.MAX_VALUE;
   }

   private static boolean sameAsPrevious(C_68333747 cameraChunk, C_26019040 planes) {
      if (cameraChunk == prevCameraChunk && Arrays.equals(KEY, prevKey)) {
         if (planes != null) {
            for (int i = 0; i < 6; i++) {
               float[] p = planes.f_03140324[i];

               for (int k = 0; k < 4; k++) {
                  if (Float.floatToIntBits(p[k]) != Float.floatToIntBits(prevPlanes[i * 4 + k])) {
                     return false;
                  }
               }
            }
         }

         return true;
      } else {
         return false;
      }
   }

   private static void keepPrevious(C_68333747 cameraChunk, C_26019040 planes) {
      prevIsLast = false;
      prevCameraChunk = cameraChunk;
      System.arraycopy(KEY, 0, prevKey, 0, KEY.length);
      if (planes != null) {
         for (int i = 0; i < 6; i++) {
            System.arraycopy(planes.f_03140324[i], 0, prevPlanes, i * 4, 4);
         }
      }
   }

   private static boolean samePlanes(C_26019040 planes) {
      for (int i = 0; i < 6; i++) {
         float[] p = planes.f_03140324[i];

         for (int k = 0; k < 4; k++) {
            if (Float.floatToIntBits(p[k]) != Float.floatToIntBits(lastPlanes[i * 4 + k])) {
               return false;
            }
         }
      }

      return true;
   }

   public static long walks() {
      return walks;
   }

   public static long skips() {
      return skips;
   }

   static {
      WorldEnd.onLeave(TerrainWalk::worldLeft);
   }
}
