package dev.aetheris.mc189.diag;

import com.sun.management.OperatingSystemMXBean;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.sound.GameSound;
import java.lang.management.ManagementFactory;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_22168528;
import net.minecraft.unmapped.C_28706180;
import net.minecraft.unmapped.C_70106630;

public final class SoundLoad {
   public static final int EACH = Integer.getInteger("aetheris.diag.soundLoad", 0);
   private static final long START_S = Long.getLong("aetheris.diag.soundLoad.start", 45L);
   private static final String[] FIGHT = new String[]{
      "game.player.hurt", "random.bow", "random.bowhit", "step.stone", "dig.stone", "random.successful_hit", "random.explode", "random.break"
   };
   private static final long PART_NS = 20000000000L;
   private static final long LOST_NS = 95000000000L;
   private static final long WINDOW_NS = 2000000000L;
   private static final int PARTS = 6;
   private static final Random RANDOM = new Random(11L);
   private static final Deque<C_70106630> LAST = new ArrayDeque<>();
   private static final double[] FRAMES = new double[EACH > 0 ? 1048576 : 0];
   private static final float QUIET = 0.02F;
   private static float volume;
   private static long began;
   private static long lastFrame;
   private static int part = -1;
   private static long partFrom;
   private static long nextSounds;
   private static int n;
   private static long callNs;
   private static int calls;
   private static long heardSum;
   private static int heardLooks;
   private static int heardMost;
   private static long cpu;
   private static long soundCpu;
   private static int tries;
   private static long windowFrom;
   private static boolean windowOfTry;
   private static double windowMost;
   private static final List<Double> AFTER_TRY = new ArrayList<>();
   private static final List<Double> WITHOUT = new ArrayList<>();

   private SoundLoad() {
   }

   public static void frame(Minecraft mc) {
      if (mc.f_26407825 != null && mc.f_28396371 != null && part <= 6) {
         long now = System.nanoTime();
         double ms = (now - lastFrame) / 1000000.0;
         lastFrame = now;
         if (began == 0L) {
            began = now;
         }

         if (part < 0) {
            if (now - began >= START_S * 1000000000L) {
               volume = mc.f_58088711.m_19614245(C_28706180.f_07609830);
               mc.f_58088711.m_81604679(C_28706180.f_07609830, 0.02F);
               begin(0, now);
            }
         } else if (part == 6) {
            lost(now, ms);
            if (part > 6) {
               mc.f_58088711.m_81604679(C_28706180.f_07609830, volume);
            }
         } else {
            if (n < FRAMES.length) {
               FRAMES[n++] = ms;
            }

            if (now - partFrom >= 20000000000L) {
               report(now);
               begin(part + 1, now);
            } else if (part % 2 == 1 && now >= nextSounds) {
               nextSounds = Math.max(nextSounds + 50000000L, now);
               sounds(mc);
            }
         }
      }
   }

   private static void begin(int next, long now) {
      part = next;
      windowFrom = now;
      nextSounds = now;
      partFrom = now;
      heardMost = 0;
      heardLooks = 0;
      calls = 0;
      n = 0;
      heardSum = 0L;
      callNs = 0L;
      LAST.clear();
      if (part == 6) {
         GameSound.testClosed = true;
         GameSound.testTries = 0;
         GameSound.testGone = true;
      } else {
         cpu = processCpu();
         soundCpu = soundCpu();
      }
   }

   private static void sounds(Minecraft mc) {
      for (int i = 0; i < EACH; i++) {
         C_70106630 s = new C_70106630(
            new C_22168528(FIGHT[RANDOM.nextInt(FIGHT.length)]),
            1.0F,
            0.8F + RANDOM.nextFloat() * 0.4F,
            (float)mc.f_28396371.f_78826675 + RANDOM.nextInt(9) - 4.0F,
            (float)mc.f_28396371.f_31030949,
            (float)mc.f_28396371.f_97691941 + RANDOM.nextInt(9) - 4.0F
         );
         long a = System.nanoTime();
         mc.m_08508000().m_76360080(s);
         callNs = callNs + (System.nanoTime() - a);
         calls++;
         LAST.addLast(s);
         if (LAST.size() > 300) {
            LAST.removeFirst();
         }
      }

      if (calls % (EACH * 10) == 0) {
         int heard = 0;

         for (C_70106630 s : LAST) {
            heard += mc.m_08508000().m_92956382(s) ? 1 : 0;
         }

         heardSum += heard;
         heardLooks++;
         heardMost = Math.max(heardMost, heard);
      }
   }

   private static void report(long now) {
      double s = (now - partFrom) / 1.0E9;
      double processMs = (processCpu() - cpu) / 1000000.0 / s;
      double soundMs = (soundCpu() - soundCpu) / 1000000.0 / s;
      double[] f = Arrays.copyOf(FRAMES, n);
      Arrays.sort(f);
      AetherisClient.LOGGER
         .info(
            String.format(
               Locale.ROOT,
               "[soundload] %3d sounds a second: %.1f FPS, frame p99 %.2f p99.9 %.2f max %.2f ms | playSound %.1f us each, %.2f ms a second | sound thread %.2f ms a second | process %.0f ms a second | playing at once: mean %.1f, most %d",
               part % 2 == 1 ? EACH * 20 : 0,
               n / s,
               f[(int)(n * 0.99)],
               f[(int)(n * 0.999)],
               f[n - 1],
               calls == 0 ? 0.0 : callNs / 1000.0 / calls,
               callNs / 1000000.0 / s,
               soundMs,
               processMs,
               heardLooks == 0 ? 0.0 : (double)heardSum / heardLooks,
               heardMost
            )
         );
   }

   private static void lost(long now, double ms) {
      windowMost = Math.max(windowMost, ms);
      int made = GameSound.testTries;
      if (made != tries || now - windowFrom >= 2000000000L) {
         if (made != tries) {
            if (tries == 0) {
               AFTER_TRY.clear();
               WITHOUT.clear();
            }
         } else {
            (windowOfTry ? AFTER_TRY : WITHOUT).add(windowMost);
         }

         windowOfTry = made != tries;
         tries = made;
         windowFrom = now;
         windowMost = windowOfTry ? ms : 0.0;
         if (now - partFrom >= 95000000000L) {
            double[] w = WITHOUT.stream().mapToDouble(Double::doubleValue).sorted().toArray();
            AetherisClient.LOGGER
               .info(
                  String.format(
                     Locale.ROOT,
                     "[soundload] no device, %d tries: longest frame in the two seconds of each try %s ms; in the other %d windows median %.2f, p90 %.2f, max %.2f ms",
                     tries,
                     AFTER_TRY.stream().map(v -> String.format(Locale.ROOT, "%.2f", v)).toList(),
                     w.length,
                     w[w.length / 2],
                     w[(int)(w.length * 0.9)],
                     w[w.length - 1]
                  )
               );
            GameSound.testClosed = false;
            part++;
         }
      }
   }

   private static long processCpu() {
      return ((OperatingSystemMXBean)ManagementFactory.getOperatingSystemMXBean()).getProcessCpuTime();
   }

   private static long soundCpu() {
      long sum = 0L;

      for (Thread thread : Thread.getAllStackTraces().keySet()) {
         if (thread.getClass().getName().endsWith("CommandThread")) {
            sum += Math.max(0L, ManagementFactory.getThreadMXBean().getThreadCpuTime(thread.threadId()));
         }
      }

      return sum;
   }
}
