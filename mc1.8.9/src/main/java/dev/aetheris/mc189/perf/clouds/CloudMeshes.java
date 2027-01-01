package dev.aetheris.mc189.perf.clouds;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.perf.Opt;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_02041937;
import net.minecraft.unmapped.C_37925375;
import org.lwjgl.opengl.GL11;

public final class CloudMeshes {
   private static final float TEX = 0.00390625F;
   private static final float EPS = 9.765625E-4F;
   private static final int FANCY_LISTS = 4;
   private static int fancyBase = -1;
   private static int fastList = -1;
   private static int fancyRotated = -1;
   private static int fastRotated = -1;
   private static boolean rotating;
   private static final float[] quad = new float[20];
   private static int quadVerts;
   public static boolean flatOrder = true;
   public static boolean abVanilla;
   public static final int BOTTOM = 0;
   public static final int TOP = 1;
   public static final int SIDE_X = 2;
   public static final int SIDE_Z = 3;
   private static boolean lastFlat;

   private CloudMeshes() {
   }

   public static boolean rotateQuads() {
      boolean flat = Opt.arcFullRequested() && ArcFrame.full() && CompatGl.flatShading();
      lastFlat = flat;
      return flat && flatOrder;
   }

   public static String flatState() {
      return "last cloud draw "
         + (lastFlat ? "flat-shaded in the compat pass" : "not flat-shaded")
         + ", quads "
         + (lastFlat && flatOrder ? "from their 4th vertex" : "as built");
   }

   public static void putRotated(FloatBuffer out, float[] src, int floats) {
      for (int q = 0; q + 20 <= floats; q += 20) {
         out.put(src, q + 15, 5);
         out.put(src, q, 15);
      }
   }

   public static void callFancy(int group) {
      boolean rotate = rotateQuads();
      if ((rotate ? fancyRotated : fancyBase) < 0) {
         buildFancy(rotate);
      }

      C_37925375.m_52628043((rotate ? fancyRotated : fancyBase) + group);
   }

   private static void buildFancy(boolean rotate) {
      int base = C_02041937.m_20884853(4);
      if (rotate) {
         fancyRotated = base;
      } else {
         fancyBase = base;
      }

      rotating = rotate;

      for (int group = 0; group < 4; group++) {
         GL11.glNewList(base + group, 4864);
         GL11.glBegin(7);

         for (int ah = -3; ah <= 4; ah++) {
            for (int ai = -3; ai <= 4; ai++) {
               tile(group, ah, ai);
            }
         }

         GL11.glEnd();
         GL11.glEndList();
      }

      rotating = false;
   }

   private static void vert(float x, float y, float z, float u, float v) {
      if (!rotating) {
         GL11.glTexCoord2f(u, v);
         GL11.glVertex3f(x, y, z);
      } else {
         int o = quadVerts * 5;
         quad[o] = x;
         quad[o + 1] = y;
         quad[o + 2] = z;
         quad[o + 3] = u;
         quad[o + 4] = v;
         if (++quadVerts == 4) {
            quadVerts = 0;

            for (int i = 0; i < 4; i++) {
               int p = (i + 3 & 3) * 5;
               GL11.glTexCoord2f(quad[p + 3], quad[p + 4]);
               GL11.glVertex3f(quad[p], quad[p + 1], quad[p + 2]);
            }
         }
      }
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
      boolean rotate = rotateQuads();
      int list = rotate ? fastRotated : fastList;
      if (list < 0) {
         list = C_02041937.m_20884853(1);
         if (rotate) {
            fastRotated = list;
         } else {
            fastList = list;
         }

         rotating = rotate;
         GL11.glNewList(list, 4864);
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
         rotating = false;
      }

      C_37925375.m_52628043(list);
   }
}
