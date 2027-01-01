package dev.aetheris.mc189.diag;

import dev.aetheris.mc189.perf.limits.ParticleCull;
import java.util.List;
import java.util.Locale;
import net.minecraft.unmapped.C_47540058;

public final class ParticleTime {
   public static final boolean ON = Boolean.getBoolean("aetheris.diag.particleTime");
   public static final String HEADER = ON
      ? ",pt_render_us,pt_record_us,pt_records,pt_tick_us,pt_fog_us,pt_ticks,pt_particles"
         + (Boolean.getBoolean("aetheris.diag.particleTouch") ? ",pt_touch,pt_touch_us" : "")
      : "";
   private static final boolean TOUCH = Boolean.getBoolean("aetheris.diag.particleTouch");
   private static int row;
   private static long touch;
   public static double sink;
   private static long start;
   private static long recordStart;
   private static boolean rendering;
   private static long render;
   private static long record;
   private static long tick;
   private static long fog;
   private static int records;
   private static int ticks;
   private static long particles;
   private static double perUs;

   private ParticleTime() {
   }

   private static boolean touchOn() {
      return TOUCH && (150 >>> row & 1) != 0;
   }

   public static void touch(List<C_47540058>[][] layers) {
      if (touchOn()) {
         long c0 = ThreadCycles.now();
         double s = 0.0;

         for (int i = 0; i < 3; i++) {
            for (List<C_47540058> list : layers[i]) {
               int k = 0;

               for (int n = list.size(); k < n; k++) {
                  C_47540058 fx = list.get(k);
                  s += fx.f_59999765
                     + fx.f_78826675
                     + fx.f_88346412
                     + fx.f_97691941
                     + fx.m_44703648()
                     + fx.m_44937450()
                     + fx.m_81920515(1.0F)
                     + ParticleCull.scale(fx);
               }
            }
         }

         sink = s;
         touch = touch + (ThreadCycles.now() - c0);
      }
   }

   public static void renderStart() {
      rendering = true;
      start = ThreadCycles.now();
   }

   public static void renderEnd() {
      render = render + (ThreadCycles.now() - start);
      rendering = false;
   }

   public static boolean recordStart() {
      if (rendering) {
         recordStart = ThreadCycles.now();
      }

      return rendering;
   }

   public static void recordEnd() {
      record = record + (ThreadCycles.now() - recordStart);
      records++;
   }

   public static void tickStart() {
      start = ThreadCycles.now();
   }

   public static void tickEnd(int count) {
      tick = tick + (ThreadCycles.now() - start);
      ticks++;
      particles += count;
   }

   public static void fogStart() {
      start = ThreadCycles.now();
   }

   public static void fogEnd() {
      fog = fog + (ThreadCycles.now() - start);
   }

   public static String finishRow(long frames) {
      if (perUs == 0.0) {
         perUs = ThreadCycles.perNanosecond(5) * 1000.0;
      }

      double f = Math.max(1L, frames) * perUs;
      double t = Math.max(1, ticks) * perUs;
      String s = perUs <= 0.0
         ? ",,,,,,,"
         : String.format(
            Locale.ROOT,
            ",%.1f,%.1f,%.1f,%.1f,%.1f,%d,%d",
            render / f,
            record / f,
            (double)records / Math.max(1L, frames),
            tick / t,
            fog / t,
            ticks,
            particles / Math.max(1, ticks)
         );
      if (TOUCH) {
         s = s + (perUs <= 0.0 ? ",," : String.format(Locale.ROOT, ",%d,%.1f", touchOn() ? 1 : 0, touch / f));
         touch = 0L;
         row = row + 1 & 7;
      }

      particles = 0L;
      fog = 0L;
      tick = 0L;
      record = 0L;
      render = 0L;
      ticks = 0;
      records = 0;
      return s;
   }
}
