package dev.aetheris.mc189.perf.cull;

import dev.aetheris.mc189.arc.TileKeep;
import dev.aetheris.mc189.perf.PerfConfig;
import net.minecraft.unmapped.C_13509111;
import net.minecraft.unmapped.C_22460678;
import net.minecraft.unmapped.C_32594356;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_44755940;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_57383223;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_85546361;
import net.minecraft.unmapped.C_93187338;

public final class TileCull {
   private static final double SIGN_SQ = PerfConfig.distanceSq("aetheris.tecull.signDistance", 0.0);
   private static final double CHEST_SQ = PerfConfig.distanceSq("aetheris.tecull.chestDistance", 0.0);
   private static final double SKULL_SQ = PerfConfig.distanceSq("aetheris.tecull.skullDistance", 0.0);
   private static final double BANNER_SQ = PerfConfig.distanceSq("aetheris.tecull.bannerDistance", 0.0);
   private static final double MARGIN = 0.25;
   private static C_60973827 frustum;
   public static boolean abOff;

   private TileCull() {
   }

   public static void begin(C_93187338 camera) {
      frustum = camera instanceof C_60973827 ? (C_60973827)camera : null;
   }

   public static void end() {
      frustum = null;
   }

   public static double limitSq(C_40735137 te) {
      if (te instanceof C_22460678) {
         return SIGN_SQ;
      } else if (te instanceof C_51369719 || te instanceof C_85546361) {
         return CHEST_SQ;
      } else if (te instanceof C_44755940) {
         return SKULL_SQ;
      } else {
         return te instanceof C_13509111 ? BANNER_SQ : Double.POSITIVE_INFINITY;
      }
   }

   public static boolean skip(C_40735137 te, double camX, double camY, double camZ) {
      if (!abOff && !TileKeep.taken(te)) {
         double up = 0.0;
         double across = 0.0;
         double limit;
         if (te instanceof C_22460678) {
            limit = SIGN_SQ;
         } else if (te instanceof C_51369719 || te instanceof C_85546361) {
            limit = CHEST_SQ;
            across = te instanceof C_51369719 ? 1.0 : 0.0;
         } else if (te instanceof C_44755940) {
            limit = SKULL_SQ;
         } else if (te instanceof C_13509111) {
            limit = BANNER_SQ;
            up = 1.0;
         } else {
            if (!(te instanceof C_57383223)) {
               return false;
            }

            limit = Double.POSITIVE_INFINITY;
            up = 1.0;
         }

         if (limit != Double.POSITIVE_INFINITY && te.m_88525252(camX, camY, camZ) > limit) {
            return true;
         } else {
            C_60973827 f = frustum;
            if (f == null) {
               return false;
            } else {
               C_32594356 p = te.m_98430793();
               int x = p.m_32364273();
               int y = p.m_62825721();
               int z = p.m_23514936();
               return !f.m_31309795(x - 0.25, y - 0.25, z - 0.25, x + 1 + across + 0.25, y + 1 + up + 0.25, z + 1 + across + 0.25);
            }
         }
      } else {
         return false;
      }
   }
}
