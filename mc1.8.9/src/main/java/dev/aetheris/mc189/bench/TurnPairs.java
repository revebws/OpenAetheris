package dev.aetheris.mc189.bench;

import dev.aetheris.mc189.AetherisClient;
import dev.aetheris.mc189.arc.EntityAbShot;
import dev.aetheris.mc189.arc.SceneEcho;
import java.net.InetSocketAddress;
import java.util.Locale;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_23708450;
import net.minecraft.unmapped.C_57778754;

final class TurnPairs {
   static final int PAIRS = Integer.getInteger("aetheris.diag.turnPairs", 0);
   static final boolean CAMERA = PAIRS > 0 || Boolean.getBoolean("aetheris.diag.turnCamera");
   private static final double REST = Double.parseDouble(System.getProperty("aetheris.diag.turnRest", "0"));
   private static final int EACH = Integer.getInteger("aetheris.diag.turnEach", 4);
   private static final double[] STOPS = new double[]{0.5, 0.25, 0.0, 0.75, 0.125, 0.625};
   private static final Random RANDOM = new Random(20261223L);
   private static float yaw = Float.NaN;
   private static float pitch;
   private static long start;
   private static int taken;
   private static long next;
   private static boolean taking;
   private static long restUntil;
   private static int rests;
   private static int walkFrom;
   static final boolean LOOK = Boolean.getBoolean("aetheris.diag.lookAround");
   private static final boolean WALK = Boolean.getBoolean("aetheris.diag.walkAround");
   private static float setYaw = Float.NaN;
   private static float setPitch;

   private TurnPairs() {
   }

   static void look(Minecraft mc, long now) {
      look(mc, now, WALK);
   }

   static boolean loopback(Minecraft mc) {
      return mc.m_55181026() != null
         && mc.m_55181026().m_35397109().m_13069039() instanceof InetSocketAddress a
         && a.getAddress() != null
         && a.getAddress().isLoopbackAddress();
   }

   static void look(Minecraft mc, long now, boolean walk) {
      C_57778754 p = mc.f_28396371;
      if (p != null && mc.f_70816363 == null && loopback(mc)) {
         if (p.f_80130373 != setYaw || p.f_03549461 != setPitch) {
            yaw = p.f_80130373;
            pitch = p.f_03549461;
            start = now;
         }

         double t = (now - start) * 1.0E-9;
         p.f_74900774 = p.f_80130373 = setYaw = yaw + (float)(40.0 * Math.sin(t * Math.PI * 2.0 / 5.0));
         p.f_45219594 = p.f_03549461 = setPitch = Math.max(-80.0F, Math.min(80.0F, pitch + (float)(5.0 * Math.sin(t * Math.PI * 2.0 / 3.0))));
         if (walk) {
            boolean left = t % 3.0 < 1.5;
            C_23708450.m_57566831(mc.f_58088711.f_20678369.m_31350030(), left);
            C_23708450.m_57566831(mc.f_58088711.f_25268871.m_31350030(), !left);
         }
      }
   }

   static void turn(Minecraft mc, long now) {
      C_57778754 p = mc.f_28396371;
      if (p != null && mc.f_70816363 == null) {
         if (Float.isNaN(yaw)) {
            yaw = p.f_80130373;
            pitch = p.f_03549461;
            start = now;
         }

         if (restUntil != 0L) {
            p.f_24826402 = 0.0;
         } else {
            double t = (now - start) * 1.0E-9;
            p.f_74900774 = p.f_80130373 = yaw + (float)(65.0 * Math.sin(t * Math.PI * 2.0 / 1.4));
            p.f_45219594 = p.f_03549461 = Math.max(-80.0F, Math.min(80.0F, pitch + (float)(14.0 * Math.sin(t * Math.PI * 2.0 / 0.9))));
            p.f_24826402 = 0.2 * Math.cos(t * Math.PI * 2.0 / 3.0);
         }
      }
   }

   static boolean step(Minecraft mc, String scene, long now) {
      if (taking) {
         int s = EntityAbShot.step(mc, "turn-" + scene + "-" + String.format(Locale.ROOT, "%02d", taken));
         if (s < 0) {
            AetherisClient.LOGGER.warn("[bench] image pairs: the opt has no switch or does not run");
            return false;
         } else {
            if (s == 0) {
               taking = false;
               CrowdLooks.hold = false;
               taken++;
               next = System.nanoTime() + 250000000L + (long)(RANDOM.nextDouble() * (REST > 0.0 ? 5.0E9 : 6.0E8));
            }

            return true;
         }
      } else {
         if (REST > 0.0 && restUntil == 0L && (rests == 0 || taken - walkFrom >= EACH)) {
            AetherisClient.LOGGER.info("[bench] {} pairs after rest {}: {}", taken - walkFrom, rests, SceneEcho.text());
            if (taken < PAIRS) {
               rest(mc.f_28396371, now);
            }
         }

         if (restUntil != 0L) {
            if (now < restUntil) {
               return true;
            }

            restUntil = 0L;
            start = now;
            walkFrom = taken;
            next = now + 100000000L + (long)(RANDOM.nextDouble() * 4.0E8);
         }

         if (taken >= PAIRS) {
            return false;
         } else {
            taking = now >= next;
            CrowdLooks.hold = taking;
            return true;
         }
      }
   }

   private static void rest(C_57778754 p, long now) {
      double x = Math.floor(p.f_78826675) + STOPS[rests++ % STOPS.length];
      p.m_70517412(x, p.f_31030949, p.f_97691941);
      p.f_24826402 = 0.0;
      restUntil = now + (long)(REST * 1.0E9);
      AetherisClient.LOGGER.info("[bench] rest {} at x {}", rests, x);
      SceneEcho.renew();
   }
}
