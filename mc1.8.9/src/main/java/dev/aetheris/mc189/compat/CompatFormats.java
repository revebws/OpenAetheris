package dev.aetheris.mc189.compat;

import java.nio.ByteBuffer;
import net.minecraft.unmapped.C_26773790;
import net.minecraft.unmapped.C_90362304;

final class CompatFormats {
   static final int A_COLOR = 1;
   static final int A_UV = 2;
   static final int A_LMAP = 4;
   static final int A_NORMAL = 8;
   private static final C_26773790 PARTICLE_NORMAL = new C_26773790()
      .m_47489906(C_90362304.f_53462083)
      .m_47489906(C_90362304.f_99783057)
      .m_47489906(C_90362304.f_98768123)
      .m_47489906(C_90362304.f_28155607)
      .m_47489906(C_90362304.f_82501723)
      .m_47489906(C_90362304.f_19647213);
   private static final int[][] LAYOUT = new int[][]{
      null,
      {12, -1, -1, -1, -1},
      {16, 12, -1, -1, -1},
      {20, -1, 12, -1, -1},
      {16, -1, -1, -1, 12},
      {24, 20, 12, -1, -1},
      {24, -1, 12, -1, 20},
      {28, 24, 12, 20, -1},
      {28, 20, 12, -1, 24},
      {28, 12, 16, 24, -1},
      {28, 12, 16, -1, 24},
      {28, 20, 12, 24, -1},
      {20, 16, 8, -1, -1},
      {32, 20, 12, 24, 28}
   };
   private static final int[] ATTRIBS = new int[LAYOUT.length];
   private static final float[] C;
   private static final float[] N;
   private static final float[] T0;
   private static final float[] T1;

   private CompatFormats() {
   }

   static int stride(int format) {
      return LAYOUT[format][0];
   }

   static int attribs(int format) {
      return ATTRIBS[format];
   }

   static int of(C_26773790 f) {
      if (f == C_90362304.f_70949019) {
         return 5;
      } else if (f == C_90362304.f_42968381) {
         return 3;
      } else if (f == C_90362304.f_58409821) {
         return 2;
      } else if (f == C_90362304.f_97182414) {
         return 10;
      } else if (f == C_90362304.f_51724203) {
         return 9;
      } else if (f == C_90362304.f_63729920) {
         return 1;
      } else if (f == C_90362304.f_56603916 || f == C_90362304.f_35765083) {
         return 6;
      } else if (f == C_90362304.f_53443463) {
         return 11;
      } else if (f == C_90362304.f_09254127) {
         return 7;
      } else if (f == C_90362304.f_99871898) {
         return 8;
      } else if (f == C_90362304.f_37969496) {
         return 4;
      } else if (f.equals(C_90362304.f_70949019)) {
         return 5;
      } else if (f.equals(C_90362304.f_42968381)) {
         return 3;
      } else if (f.equals(C_90362304.f_58409821)) {
         return 2;
      } else if (f.equals(C_90362304.f_97182414)) {
         return 10;
      } else if (f.equals(C_90362304.f_51724203)) {
         return 9;
      } else if (f.equals(C_90362304.f_63729920)) {
         return 1;
      } else if (f.equals(C_90362304.f_35765083)) {
         return 6;
      } else if (f.equals(C_90362304.f_53443463)) {
         return 11;
      } else if (f.equals(C_90362304.f_09254127)) {
         return 7;
      } else if (f.equals(C_90362304.f_99871898)) {
         return 8;
      } else if (f.equals(C_90362304.f_37969496)) {
         return 4;
      } else {
         return f.equals(PARTICLE_NORMAL) ? 13 : 0;
      }
   }

   static void leaveLastVertex(int format, ByteBuffer b, int base, int count, int updates, boolean byteNormal127) {
      if (updates != 0 && count != 0) {
         int[] l = LAYOUT[format];
         int p = base + (count - 1) * l[0];
         float[] c = null;
         float[] n = null;
         float[] t0 = null;
         float[] t1 = null;
         if (l[1] >= 0 && (updates & 1) != 0) {
            c = C;

            for (int i = 0; i < 4; i++) {
               c[i] = (b.get(p + l[1] + i) & 255) / 255.0F;
            }
         }

         if (l[2] >= 0 && (updates & 4) != 0) {
            t0 = T0;
            t0[0] = b.getFloat(p + l[2]);
            t0[1] = b.getFloat(p + l[2] + 4);
         }

         if (l[3] >= 0 && (updates & 8) != 0) {
            t1 = T1;
            t1[0] = b.getShort(p + l[3]);
            t1[1] = b.getShort(p + l[3] + 2);
         }

         if (l[4] >= 0 && (updates & 2) != 0) {
            n = N;

            for (int i = 0; i < 3; i++) {
               byte v = b.get(p + l[4] + i);
               n[i] = byteNormal127 ? Math.max(v / 127.0F, -1.0F) : (2 * v + 1) / 255.0F;
            }
         }

         CompatGl.setCurrentFromVertex(0, c, n, t0, t1);
      }
   }

   static void leaveUnknown(int format, int updates) {
      int[] l = LAYOUT[format];
      int u = (l[1] >= 0 ? 1 : 0) | (l[2] >= 0 ? 4 : 0) | (l[3] >= 0 ? 8 : 0) | (l[4] >= 0 ? 2 : 0);
      if ((u & updates) != 0) {
         CompatGl.setCurrentFromVertex(u & updates, null, null, null, null);
      }
   }

   static {
      for (int f = 1; f < LAYOUT.length; f++) {
         int[] l = LAYOUT[f];
         ATTRIBS[f] = (l[1] >= 0 ? 1 : 0) | (l[2] >= 0 ? 2 : 0) | (l[3] >= 0 ? 4 : 0) | (l[4] >= 0 ? 8 : 0);
      }

      C = new float[4];
      N = new float[3];
      T0 = new float[2];
      T1 = new float[2];
   }
}
