package dev.aetheris.mc189.compat;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.unmapped.C_16155876;
import net.minecraft.unmapped.C_37925375;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

public final class OverlayState {
   private static final int DEPTH = 1;
   private static final int BLEND = 2;
   private static final int ALPHA = 4;
   private static final int LIGHT = 8;
   private static final int CULL = 16;
   private static final int FOG = 32;
   private static final int TEXTURE = 64;
   private static final int[] GL_CAPS = new int[]{2929, 3042, 3008, 2896, 2884, 2912, 3553};
   private static final int[] ARC_CAPS = new int[]{2, 1, 16, 64, 8, 32, 1024};
   private static int caps;
   private static int texture;
   private static int shade;
   private static final int[] blend = new int[4];
   private static final int[] view = new int[4];
   private static final float[] color = new float[4];
   private static IntBuffer ints;
   private static FloatBuffer floats;

   private OverlayState() {
   }

   public static void begin(int width, int height, float scale) {
      C_37925375.m_79158255(C_16155876.f_46745136);
      if (CompatGl.glOff) {
         mirrored();
      } else {
         read();
      }

      C_37925375.m_21251773();
      C_37925375.m_04437956();
      C_37925375.m_96682108();
      C_37925375.m_31619385();
      C_37925375.m_22122865(0, 0, width, height);
      C_37925375.m_76931806(5889);
      C_37925375.m_55305366();
      C_37925375.m_89802155();
      C_37925375.m_80062613(0.0, (double)width / scale, (double)height / scale, 0.0, -1.0, 1.0);
      C_37925375.m_76931806(5888);
      C_37925375.m_55305366();
      C_37925375.m_89802155();
   }

   public static void end() {
      C_37925375.m_76931806(5889);
      C_37925375.m_23590488();
      C_37925375.m_76931806(5888);
      C_37925375.m_23590488();
      C_37925375.m_22122865(view[0], view[1], view[2], view[3]);
      if ((caps & 1) != 0) {
         C_37925375.m_62426402();
      } else {
         C_37925375.m_21251773();
      }

      if ((caps & 2) != 0) {
         C_37925375.m_94088189();
      } else {
         C_37925375.m_72824863();
      }

      if ((caps & 4) != 0) {
         C_37925375.m_65692258();
      } else {
         C_37925375.m_34926523();
      }

      if ((caps & 8) != 0) {
         C_37925375.m_58735801();
      } else {
         C_37925375.m_04437956();
      }

      if ((caps & 16) != 0) {
         C_37925375.m_15324905();
      } else {
         C_37925375.m_96682108();
      }

      if ((caps & 32) != 0) {
         C_37925375.m_95177463();
      } else {
         C_37925375.m_31619385();
      }

      if ((caps & 64) != 0) {
         C_37925375.m_33736929();
      } else {
         C_37925375.m_52015173();
      }

      C_37925375.m_55656894(blend[0], blend[1], blend[2], blend[3]);
      C_37925375.m_10475227(shade);
      C_37925375.m_20466433(texture);
      C_37925375.m_64365553(color[0], color[1], color[2], color[3]);
   }

   private static void mirrored() {
      caps = 0;

      for (int i = 0; i < ARC_CAPS.length; i++) {
         caps = caps | ((CompatGl.caps & ARC_CAPS[i]) != 0 ? 1 << i : 0);
      }

      blend[0] = CompatGl.blendSrcRgb;
      blend[1] = CompatGl.blendDstRgb;
      blend[2] = CompatGl.blendSrcAlpha;
      blend[3] = CompatGl.blendDstAlpha;
      shade = CompatGl.flatShading() ? 7424 : 7425;
      texture = CompatGl.bound[0];
      System.arraycopy(CompatGl.color, 0, color, 0, 4);
      CompatGl.viewportBox(view);
   }

   private static void read() {
      if (ints == null) {
         ints = BufferUtils.createIntBuffer(16);
         floats = BufferUtils.createFloatBuffer(16);
      }

      caps = 0;

      for (int i = 0; i < GL_CAPS.length; i++) {
         caps = caps | (GL11.glIsEnabled(GL_CAPS[i]) ? 1 << i : 0);
      }

      blend[0] = GL11.glGetInteger(32969);
      blend[1] = GL11.glGetInteger(32968);
      blend[2] = GL11.glGetInteger(32971);
      blend[3] = GL11.glGetInteger(32970);
      shade = GL11.glGetInteger(2900);
      texture = GL11.glGetInteger(32873);
      ints.clear();
      GL11.glGetInteger(2978, ints);
      ints.get(view);
      floats.clear();
      GL11.glGetFloat(2816, floats);
      floats.get(color);
   }
}
