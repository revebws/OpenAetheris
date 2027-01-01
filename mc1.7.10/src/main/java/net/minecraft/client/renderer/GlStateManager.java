package net.minecraft.client.renderer;

import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_16155876;
import org.lwjgl.opengl.GL11;

public final class GlStateManager {
   private GlStateManager() {
   }

   private static void set(int capability, boolean on) {
      if (on) {
         GL11.glEnable(capability);
      } else {
         GL11.glDisable(capability);
      }
   }

   public static void enableAlpha() {
      set(3008, true);
   }

   public static void disableAlpha() {
      set(3008, false);
   }

   public static void alphaFunc(int func, float ref) {
      GL11.glAlphaFunc(func, ref);
   }

   public static void enableBlend() {
      set(3042, true);
   }

   public static void disableBlend() {
      set(3042, false);
   }

   public static void blendFunc(int source, int target) {
      GL11.glBlendFunc(source, target);
   }

   public static void tryBlendFuncSeparate(int source, int target, int sourceAlpha, int targetAlpha) {
      C_16155876.m_16089536(source, target, sourceAlpha, targetAlpha);
   }

   public static void enableDepth() {
      set(2929, true);
   }

   public static void disableDepth() {
      set(2929, false);
   }

   public static void depthFunc(int func) {
      GL11.glDepthFunc(func);
   }

   public static void depthMask(boolean write) {
      GL11.glDepthMask(write);
   }

   public static void colorMask(boolean r, boolean g, boolean b, boolean a) {
      GL11.glColorMask(r, g, b, a);
   }

   public static void enableCull() {
      set(2884, true);
   }

   public static void disableCull() {
      set(2884, false);
   }

   public static void cullFace(int face) {
      GL11.glCullFace(face);
   }

   public static void enablePolygonOffset() {
      set(32823, true);
   }

   public static void disablePolygonOffset() {
      set(32823, false);
   }

   public static void doPolygonOffset(float factor, float units) {
      GL11.glPolygonOffset(factor, units);
   }

   public static void enableFog() {
      set(2912, true);
   }

   public static void disableFog() {
      set(2912, false);
   }

   public static void enableLighting() {
      set(2896, true);
   }

   public static void disableLighting() {
      set(2896, false);
   }

   public static void enableLight(int light) {
      set(16384 + light, true);
   }

   public static void disableLight(int light) {
      set(16384 + light, false);
   }

   public static void enableColorMaterial() {
      set(2903, true);
   }

   public static void disableColorMaterial() {
      set(2903, false);
   }

   public static void colorMaterial(int face, int mode) {
      GL11.glColorMaterial(face, mode);
   }

   public static void enableNormalize() {
      set(2977, true);
   }

   public static void disableNormalize() {
      set(2977, false);
   }

   public static void enableRescaleNormal() {
      set(32826, true);
   }

   public static void disableRescaleNormal() {
      set(32826, false);
   }

   public static void shadeModel(int mode) {
      GL11.glShadeModel(mode);
   }

   public static void setActiveTexture(int unit) {
      C_16155876.m_30612862(unit);
   }

   public static void enableTexture2D() {
      set(3553, true);
   }

   public static void disableTexture2D() {
      set(3553, false);
   }

   public static void bindTexture(int texture) {
      GL11.glBindTexture(3553, texture);
   }

   public static int generateTexture() {
      return GL11.glGenTextures();
   }

   public static void deleteTexture(int texture) {
      GL11.glDeleteTextures(texture);
   }

   public static void color(float r, float g, float b, float a) {
      GL11.glColor4f(r, g, b, a);
   }

   public static void color(float r, float g, float b) {
      GL11.glColor4f(r, g, b, 1.0F);
   }

   public static void resetColor() {
   }

   public static void matrixMode(int mode) {
      GL11.glMatrixMode(mode);
   }

   public static void loadIdentity() {
      GL11.glLoadIdentity();
   }

   public static void pushMatrix() {
      GL11.glPushMatrix();
   }

   public static void popMatrix() {
      GL11.glPopMatrix();
   }

   public static void translate(float x, float y, float z) {
      GL11.glTranslatef(x, y, z);
   }

   public static void translate(double x, double y, double z) {
      GL11.glTranslated(x, y, z);
   }

   public static void rotate(float angle, float x, float y, float z) {
      GL11.glRotatef(angle, x, y, z);
   }

   public static void scale(float x, float y, float z) {
      GL11.glScalef(x, y, z);
   }

   public static void scale(double x, double y, double z) {
      GL11.glScaled(x, y, z);
   }

   public static void multMatrix(FloatBuffer matrix) {
      GL11.glMultMatrix(matrix);
   }

   public static void ortho(double left, double right, double bottom, double top, double near, double far) {
      GL11.glOrtho(left, right, bottom, top, near, far);
   }

   public static void getFloat(int name, FloatBuffer out) {
      GL11.glGetFloat(name, out);
   }

   public static void viewport(int x, int y, int width, int height) {
      GL11.glViewport(x, y, width, height);
   }

   public static void clearColor(float r, float g, float b, float a) {
      GL11.glClearColor(r, g, b, a);
   }

   public static void clearDepth(double depth) {
      GL11.glClearDepth(depth);
   }

   public static void clear(int mask) {
      GL11.glClear(mask);
   }

   public static void callList(int list) {
      GL11.glCallList(list);
   }
}
