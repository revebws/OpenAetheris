package dev.aetheris.mc1710.perf.cull;

import net.minecraft.unmapped.C_22460678;
import net.minecraft.unmapped.C_40735137;
import net.minecraft.unmapped.C_44755940;
import net.minecraft.unmapped.C_51369719;
import net.minecraft.unmapped.C_57383223;
import net.minecraft.unmapped.C_60973827;
import net.minecraft.unmapped.C_85546361;
import net.minecraft.unmapped.C_93187338;

public final class TileCull {
   private static final double MARGIN = 0.25;
   private static C_60973827 frustum;

   private TileCull() {
   }

   public static void begin(C_93187338 culler) {
      frustum = culler instanceof C_60973827 ? (C_60973827)culler : null;
   }

   public static void end() {
      frustum = null;
   }

   public static boolean skip(C_40735137 be) {
      C_60973827 f = frustum;
      if (f == null) {
         return false;
      } else {
         double up = 0.0;
         double across = 0.0;
         if (be instanceof C_51369719) {
            across = 1.0;
         } else if (be instanceof C_57383223) {
            up = 1.0;
         } else if (!(be instanceof C_22460678) && !(be instanceof C_85546361) && !(be instanceof C_44755940)) {
            return false;
         }

         int x = be.f_07118142;
         int y = be.f_33969464;
         int z = be.f_77944174;
         return !f.m_31309795(x - 0.25, y - 0.25, z - 0.25, x + 1 + across + 0.25, y + 1 + up + 0.25, z + 1 + across + 0.25);
      }
   }
}
