package dev.aetheris.mc189.arc;

import dev.aetheris.mc189.AetherisClient;
import java.util.Arrays;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_64041439;

public final class ScenePairs {
   private static final int[] AT = times(System.getProperty("aetheris.diag.scenePairs", ""));
   public static final boolean ON = AT.length > 0;
   private static C_64041439 world;
   private static int worlds;
   private static long since;
   private static int next;
   private static boolean taking;

   private ScenePairs() {
   }

   private static int[] times(String list) {
      return Arrays.stream(list.split(",")).map(String::trim).filter(s -> s.matches("[0-9]+")).mapToInt(Integer::parseInt).sorted().toArray();
   }

   public static void frame(Minecraft mc, long now) {
      if (taking) {
         int left = EntityAbShot.step(mc, "scene-" + worlds + "-" + AT[next]);
         if (left < 0) {
            AetherisClient.LOGGER.warn("[tickscene] no image pair: the scene is off, or -Daetheris.abshot.opt=tickscene is missing");
         }

         if (left <= 0) {
            taking = false;
            next++;
         }
      } else {
         if (mc.f_26407825 != world) {
            world = mc.f_26407825;
            since = now;
            next = 0;
            worlds++;
         }

         taking = world != null && mc.f_28396371 != null && next < AT.length && now - since >= AT[next] * 1000000000L;
      }
   }
}
