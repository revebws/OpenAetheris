package dev.aetheris.mc1710.perf.clouds;

import org.lwjgl.opengl.GL11;

public final class CloudMeshes {
   private static final float TEX = 0.00390625F;
   private static final float EPS = 9.765625E-4F;
   private static final int FANCY_LISTS = 4;
   private static int fancyBase = -1;
   private static int fastList = -1;
   public static boolean abVanilla;
   public static final int BOTTOM = 0;
   public static final int TOP = 1;
   public static final int SIDE_X = 2;
   public static final int SIDE_Z = 3;

   private CloudMeshes() {
   }

   public static void callFancy(int group) {
      if (fancyBase < 0) {
         buildFancy();
      }

      GL11.glCallList(fancyBase + group);
   }

   private static void buildFancy() {
      fancyBase = GL11.glGenLists(4);

      for (int group = 0; group < 4; group++) {
         GL11.glNewList(fancyBase + group, 4864);
         GL11.glBegin(7);

         for (int ah = -3; ah <= 4; ah++) {
            for (int ai = -3; ai <= 4; ai++) {
               tile(group, ah, ai);
            }
         }

         GL11.glEnd();
         GL11.glEndList();
      }
   }

   private static void vert(float x, float y, float z, float u, float v) {
      GL11.glTexCoord2f(u, v);
      GL11.glVertex3f(x, y, z);
   }

   private static void tile(int group, int ah, int ai) {
      float aj = ah * 8;
      float ak = ai * 8;
      float al = aj;
      float am = ak;
      switch (group) {
         case 0:
            vert(aj + 0.0F, 0.0F, ak + 8.0F, (aj + 0.0F) * 0.00390625F, (ak + 8.0F) * 0.00390625F);
            vert(aj + 8.0F, 0.0F, ak + 8.0F, (aj + 8.0F) * 0.00390625F, (ak + 8.0F) * 0.00390625F);
            vert(aj + 8.0F, 0.0F, ak + 0.0F, (aj + 8.0F) * 0.00390625F, (ak + 0.0F) * 0.00390625F);
            vert(aj + 0.0F, 0.0F, ak + 0.0F, (aj + 0.0F) * 0.00390625F, (ak + 0.0F) * 0.00390625F);
            break;
         case 1:
            vert(aj + 0.0F, 3.9990234F, ak + 8.0F, (aj + 0.0F) * 0.00390625F, (ak + 8.0F) * 0.00390625F);
            vert(aj + 8.0F, 3.9990234F, ak + 8.0F, (aj + 8.0F) * 0.00390625F, (ak + 8.0F) * 0.00390625F);
            vert(aj + 8.0F, 3.9990234F, ak + 0.0F, (aj + 8.0F) * 0.00390625F, (ak + 0.0F) * 0.00390625F);
            vert(aj + 0.0F, 3.9990234F, ak + 0.0F, (aj + 0.0F) * 0.00390625F, (ak + 0.0F) * 0.00390625F);
            break;
         case 2:
            if (ah > -1) {
               for (int an = 0; an < 8; an++) {
                  float x = al + an + 0.0F;
                  float u = (aj + an + 0.5F) * 0.00390625F;
                  vert(x, 0.0F, am + 8.0F, u, (ak + 8.0F) * 0.00390625F);
                  vert(x, 4.0F, am + 8.0F, u, (ak + 8.0F) * 0.00390625F);
                  vert(x, 4.0F, am + 0.0F, u, (ak + 0.0F) * 0.00390625F);
                  vert(x, 0.0F, am + 0.0F, u, (ak + 0.0F) * 0.00390625F);
               }
            }

            if (ah <= 1) {
               for (int an = 0; an < 8; an++) {
                  float x = al + an + 1.0F - 9.765625E-4F;
                  float u = (aj + an + 0.5F) * 0.00390625F;
                  vert(x, 0.0F, am + 8.0F, u, (ak + 8.0F) * 0.00390625F);
                  vert(x, 4.0F, am + 8.0F, u, (ak + 8.0F) * 0.00390625F);
                  vert(x, 4.0F, am + 0.0F, u, (ak + 0.0F) * 0.00390625F);
                  vert(x, 0.0F, am + 0.0F, u, (ak + 0.0F) * 0.00390625F);
               }
            }
            break;
         default:
            if (ai > -1) {
               for (int an = 0; an < 8; an++) {
                  float z = am + an + 0.0F;
                  float v = (ak + an + 0.5F) * 0.00390625F;
                  vert(al + 0.0F, 4.0F, z, (aj + 0.0F) * 0.00390625F, v);
                  vert(al + 8.0F, 4.0F, z, (aj + 8.0F) * 0.00390625F, v);
                  vert(al + 8.0F, 0.0F, z, (aj + 8.0F) * 0.00390625F, v);
                  vert(al + 0.0F, 0.0F, z, (aj + 0.0F) * 0.00390625F, v);
               }
            }

            if (ai <= 1) {
               for (int an = 0; an < 8; an++) {
                  float z = am + an + 1.0F - 9.765625E-4F;
                  float v = (ak + an + 0.5F) * 0.00390625F;
                  vert(al + 0.0F, 4.0F, z, (aj + 0.0F) * 0.00390625F, v);
                  vert(al + 8.0F, 4.0F, z, (aj + 8.0F) * 0.00390625F, v);
                  vert(al + 8.0F, 0.0F, z, (aj + 8.0F) * 0.00390625F, v);
                  vert(al + 0.0F, 0.0F, z, (aj + 0.0F) * 0.00390625F, v);
               }
            }
      }
   }

   public static void callFast() {
      if (fastList < 0) {
         fastList = GL11.glGenLists(1);
         GL11.glNewList(fastList, 4864);
         GL11.glBegin(7);
         float c = 4.8828125E-4F;

         for (int u = -256; u < 256; u += 32) {
            for (int v = -256; v < 256; v += 32) {
               vert(u + 0, 0.0F, v + 32, (u + 0) * 4.8828125E-4F, (v + 32) * 4.8828125E-4F);
               vert(u + 32, 0.0F, v + 32, (u + 32) * 4.8828125E-4F, (v + 32) * 4.8828125E-4F);
               vert(u + 32, 0.0F, v + 0, (u + 32) * 4.8828125E-4F, (v + 0) * 4.8828125E-4F);
               vert(u + 0, 0.0F, v + 0, (u + 0) * 4.8828125E-4F, (v + 0) * 4.8828125E-4F);
            }
         }

         GL11.glEnd();
         GL11.glEndList();
      }

      GL11.glCallList(fastList);
   }
}
