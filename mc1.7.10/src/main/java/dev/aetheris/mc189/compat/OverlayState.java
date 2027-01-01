package dev.aetheris.mc189.compat;

import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.unmapped.C_16155876;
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
      GlStateManager.setActiveTexture(C_16155876.f_46745136);
      if (CompatGl.glOff) {
         mirrored();
      } else {
         read();
      }

      GlStateManager.disableDepth();
      GlStateManager.disableLighting();
      GlStateManager.disableCull();
      GlStateManager.disableFog();
      GlStateManager.viewport(0, 0, width, height);
      GlStateManager.matrixMode(5889);
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
      GlStateManager.ortho(0.0, (double)width / scale, (double)height / scale, 0.0, -1.0, 1.0);
      GlStateManager.matrixMode(5888);
      GlStateManager.pushMatrix();
      GlStateManager.loadIdentity();
   }

   public static void end() {
      GlStateManager.matrixMode(5889);
      GlStateManager.popMatrix();
      GlStateManager.matrixMode(5888);
      GlStateManager.popMatrix();
      GlStateManager.viewport(view[0], view[1], view[2], view[3]);
      if ((caps & 1) != 0) {
         GlStateManager.enableDepth();
      } else {
         GlStateManager.disableDepth();
      }

      if ((caps & 2) != 0) {
         GlStateManager.enableBlend();
      } else {
         GlStateManager.disableBlend();
      }

      if ((caps & 4) != 0) {
         GlStateManager.enableAlpha();
      } else {
         GlStateManager.disableAlpha();
      }

      if ((caps & 8) != 0) {
         GlStateManager.enableLighting();
      } else {
         GlStateManager.disableLighting();
      }

      if ((caps & 16) != 0) {
         GlStateManager.enableCull();
      } else {
         GlStateManager.disableCull();
      }

      if ((caps & 32) != 0) {
         GlStateManager.enableFog();
      } else {
         GlStateManager.disableFog();
      }

      if ((caps & 64) != 0) {
         GlStateManager.enableTexture2D();
      } else {
         GlStateManager.disableTexture2D();
      }

      GlStateManager.tryBlendFuncSeparate(blend[0], blend[1], blend[2], blend[3]);
      GlStateManager.shadeModel(shade);
      GlStateManager.bindTexture(texture);
      GlStateManager.color(color[0], color[1], color[2], color[3]);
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
