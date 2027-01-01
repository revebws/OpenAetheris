package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.AetherisClient;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_57778754;

final class TurnPhases {
   private static final double SECONDS = Double.parseDouble(System.getProperty("aetheris.diag.turnPhases", "0"));
   static final boolean ON = SECONDS > 0.0;
   private static final String[] NAMES = new String[]{"standing", "turning slowly", "turning quickly", "walking", "walking and turning"};
   private static final double[] SWING = new double[]{0.0, 8.0, 1.4, 0.0, 4.0};
   private static final boolean[] WALK = new boolean[]{false, false, false, true, true};
   private static final int ROUNDS = 2;
   private static int phase = -1;
   private static long start;
   private static float yaw;

   private TurnPhases() {
   }

   static boolean step(Minecraft mc, long now) {
      C_57778754 p = mc.f_28396371;
      if (p == null) {
         return false;
      } else {
         if (phase < 0) {
            yaw = p.f_80130373;
         }

         if (phase < 0 || now - start >= SECONDS * 1.0E9) {
            phase++;
            start = now;
            if (phase >= NAMES.length * 2) {
               AetherisClient.LOGGER.info("[bench] phase over");
               return false;
            }

            AetherisClient.LOGGER.info("[bench] phase {}: {}", phase / NAMES.length + 1, NAMES[phase % NAMES.length]);
         }

         int kind = phase % NAMES.length;
         double t = (now - start) * 1.0E-9;
         float to = SWING[kind] == 0.0 ? yaw : yaw + (float)(65.0 * Math.sin(t * Math.PI * 2.0 / SWING[kind]));
         p.f_74900774 = p.f_80130373 = to;
         p.f_24826402 = WALK[kind] ? 0.2 * Math.cos(t * Math.PI * 2.0 / 6.0) : 0.0;
         return true;
      }
   }
}
