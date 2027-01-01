package dev.aetheris.mc189.perf.particle;

import dev.aetheris.mc189.perf.Opt;
import java.util.List;
import net.minecraft.unmapped.C_47540058;

public final class ParticleTouch {
   public static final boolean ON = Opt.enabled("particletouch");
   private static final int AHEAD = 64;
   private static boolean use = true;
   private static List<C_47540058> list;
   private static int next;
   private static int left;
   private static double sum;

   private ParticleTouch() {
   }

   public static void pair(boolean on) {
      use = on;
   }

   public static void begin(List<C_47540058> particles) {
      if (ON && use) {
         list = particles;
         left = 0;
         next = 0;
      }
   }

   public static void one() {
      if (ON && --left < 0 && list != null) {
         some();
      }
   }

   public static void end() {
      list = null;
   }

   private static void some() {
      List<C_47540058> l = list;
      int from = next;
      int to = Math.min(l.size(), from + 64);
      double s = 0.0;

      for (int i = from; i < to; i++) {
         C_47540058 fx = l.get(i);
         s += fx.f_46101576 + fx.f_24826402 + fx.f_93723721 + fx.f_89295741 + fx.f_04365121 + fx.f_11819711 + fx.m_44703648() + fx.m_41837471().f_87518512;
      }

      sum = s;
      next = to;
      left = to - from - 1;
   }
}
