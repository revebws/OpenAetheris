package dev.aetheris.mc1710.bench;

import dev.aetheris.mc1710.perf.chunks.ChunkList;
import dev.aetheris.mc1710.perf.clouds.CloudMeshes;
import dev.aetheris.mc1710.perf.flat.FlatLists;
import dev.aetheris.mc1710.perf.matrix.MatrixMirror;
import dev.aetheris.mc1710.perf.vis.SectionVisibility;
import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.game.Game;
import java.text.SimpleDateFormat;
import java.util.Date;
import net.minecraft.client.Minecraft;
import net.minecraft.unmapped.C_42232651;
import net.minecraft.unmapped.C_51413985;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public final class AbShot {
   private static final Logger LOGGER = LogManager.getLogger("aetheris");
   private static final String OPT = System.getProperty("aetheris.abshot.opt");
   private static final long AT_MS = Long.getLong("aetheris.abshot.at", 20000L);
   private static final String PITCH = System.getProperty("aetheris.abshot.pitch");
   private static final String YAW = System.getProperty("aetheris.abshot.yaw");
   private static final String GRAPHICS = System.getProperty("aetheris.abshot.graphics");
   private static final boolean QUIT = Boolean.getBoolean("aetheris.abshot.quit");
   private static final boolean DEBUG_SCREEN = Boolean.getBoolean("aetheris.abshot.debug");
   private static final long REBUILD_MS = Long.getLong("aetheris.abshot.rebuildMs", 10000L);
   public static boolean frozen;
   private static int step = OPT != null && known(OPT) ? 0 : -1;
   private static long worldSince;
   private static String stem;
   private static long shootAt;
   private static boolean fancyBefore;
   private static String pair;
   private static Runnable second;
   private static Runnable back;
   private static int phase;
   private static int quiet;
   private static long since;

   private AbShot() {
   }

   public static void pair(String name, Runnable change, Runnable undo) {
      pair = name;
      second = change;
      back = undo;
      phase = 0;
      since = 0L;
   }

   private static void pairLoop(Minecraft mc) {
      if (!ArcFrame.screenshotBusy()) {
         if (since == 0L) {
            frozen = true;
            (phase == 1 ? second : back).run();
            since = System.currentTimeMillis();
            quiet = 0;
         } else {
            quiet = Game.waitingSections(mc) == 0 ? quiet + 1 : 0;
            if (quiet >= 10 || System.currentTimeMillis() - since >= 8000L) {
               since = 0L;
               if (phase == 2) {
                  pair = null;
                  frozen = false;
               } else {
                  shot(mc, pair + (phase == 0 ? "-on.png" : "-off.png"));
                  phase++;
               }
            }
         }
      }
   }

   private static boolean known(String opt) {
      if (!"clouds".equals(opt) && !"chunklist".equals(opt) && !"matrices".equals(opt) && !"viscull".equals(opt) && !"flatlists".equals(opt)) {
         LOGGER.warn("[abshot] unknown opt {}", opt);
         return false;
      } else {
         return true;
      }
   }

   private static void setOff(boolean off) {
      if ("clouds".equals(OPT)) {
         CloudMeshes.abVanilla = off;
      } else if ("chunklist".equals(OPT)) {
         ChunkList.abOff = off;
      } else if ("matrices".equals(OPT)) {
         MatrixMirror.abOff = off;
      } else if ("viscull".equals(OPT)) {
         SectionVisibility.abOff = off;
      } else if ("flatlists".equals(OPT)) {
         FlatLists.abOff = off;
      }
   }

   private static long switchTo(Minecraft mc, boolean off) {
      setOff(off);
      if ("flatlists".equals(OPT)) {
         mc.f_48619021.m_12518137();
         return System.currentTimeMillis() + REBUILD_MS;
      } else {
         return 0L;
      }
   }

   public static void onLoopStart(Minecraft mc) {
      if (pair != null) {
         pairLoop(mc);
      } else if (step >= 0) {
         try {
            switch (step) {
               case 0:
                  if (mc.f_26407825 != null && mc.f_28396371 != null && mc.f_70816363 == null) {
                     long now = System.currentTimeMillis();
                     if (worldSince == 0L) {
                        worldSince = now;
                     }

                     C_42232651 p = mc.f_28396371;
                     if (PITCH != null) {
                        p.f_03549461 = p.f_45219594 = Float.parseFloat(PITCH);
                     }

                     if (YAW != null) {
                        p.f_80130373 = p.f_74900774 = Float.parseFloat(YAW);
                     }

                     if (DEBUG_SCREEN) {
                        mc.f_58088711.f_63869242 = true;
                     }

                     if (now - worldSince < AT_MS) {
                        return;
                     }

                     fancyBefore = mc.f_58088711.f_76039125;
                     if (GRAPHICS != null) {
                        mc.f_58088711.f_76039125 = "fancy".equalsIgnoreCase(GRAPHICS);
                     }

                     stem = "abshot-" + OPT + "-" + new SimpleDateFormat("yyyyMMdd-HHmmss").format(new Date());
                     frozen = true;
                     shootAt = switchTo(mc, false);
                     step = 1;
                     return;
                  }

                  worldSince = 0L;
                  return;
               case 1:
                  if (System.currentTimeMillis() < shootAt) {
                     return;
                  }

                  shot(mc, stem + "-on.png");
                  shootAt = switchTo(mc, true);
                  step = 2;
                  return;
               case 2:
                  if (System.currentTimeMillis() < shootAt) {
                     return;
                  }

                  shot(mc, stem + "-off.png");
                  setOff(false);
                  mc.f_58088711.f_76039125 = fancyBefore;
                  frozen = false;
                  step = -1;
                  LOGGER.info("[abshot] pair taken: screenshots/{}-on.png and -off.png", stem);
                  if (QUIT) {
                     mc.m_12353564();
                  }

                  return;
            }
         } catch (RuntimeException var4) {
            frozen = false;
            setOff(false);
            step = -1;
            LOGGER.warn("[abshot] stopped", var4);
         }
      }
   }

   private static void shot(Minecraft mc, String file) {
      C_51413985.m_82944719(mc.f_25803373, file, mc.f_31800787, mc.f_74192110, mc.m_17688331());
      LOGGER.info("[abshot] screenshots/{}", file);
   }
}
