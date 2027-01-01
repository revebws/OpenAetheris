package dev.aetheris.mc189.arc;

import dev.aetheris.arc.api.ArcRenderer;
import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.perf.Opt;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;

final class SceneRate {
   private static final boolean ON = Opt.tickSceneRequested() && Boolean.getBoolean("aetheris.diag.tickSceneRate");
   private static ArcRenderer of;
   private static long[] before;
   private static long since;
   private static int frames;
   private static int turning;
   private static double turned;
   private static double moved;
   private static boolean camera;
   private static float yaw;
   private static float pitch;
   private static double x;
   private static double y;
   private static double z;

   private SceneRate() {
   }

   static void frame(ArcRenderer r, Minecraft mc) {
      if (ON) {
         count(r, mc.m_67314413());
      }
   }

   private static void count(ArcRenderer r, C_42232651 e) {
      long now = System.nanoTime();
      if (r == of && e != null) {
         look(e);
         frames++;
         if (now - since >= 1000000000L) {
            long[] c = r.sceneCounts();
            if (c != null && before != null) {
               line(now - since, c, before);
            }

            restart(now, c);
         }
      } else {
         of = r;
         camera = false;
         restart(now, null);
      }
   }

   private static void look(C_42232651 e) {
      if (camera) {
         double d = Math.abs(e.f_80130373 - yaw) + Math.abs(e.f_03549461 - pitch);
         turned += d;
         turning += d > 0.0 ? 1 : 0;
         moved = moved + Math.sqrt((e.f_78826675 - x) * (e.f_78826675 - x) + (e.f_31030949 - y) * (e.f_31030949 - y) + (e.f_97691941 - z) * (e.f_97691941 - z));
      }

      camera = true;
      yaw = e.f_80130373;
      pitch = e.f_03549461;
      x = e.f_78826675;
      y = e.f_31030949;
      z = e.f_97691941;
   }

   private static void restart(long now, long[] counts) {
      since = now;
      before = counts;
      frames = 0;
      turning = 0;
      turned = 0.0;
      moved = 0.0;
   }

   private static void line(long ns, long[] c, long[] b) {
      AetherisClient.LOGGER
         .info(
            String.format(
               Locale.ROOT,
               "[tickscene] rate: %.2f s, %d frames (%d turned, %.1f degrees, %.2f blocks), %d views, %d sortings: %d new rows, %d another loop, %d other records of today, %d other bodies seen; %d bodies came, %d went",
               ns * 1.0E-9,
               frames,
               turning,
               turned,
               moved,
               c[0] - b[0],
               c[1] - b[1],
               c[2] - b[2],
               c[3] - b[3],
               c[4] - b[4],
               c[5] - b[5],
               c[6] - b[6],
               c[7] - b[7]
            )
         );
   }
}
