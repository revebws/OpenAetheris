package dev.aetheris.mc189.perf.mixin.compat;

import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.compat.CompatHooks;
import dev.aetheris.mc189.compat.CompatRecorder;
import java.nio.ByteBuffer;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {GL11.class},
   remap = false
)
public abstract class GL11CompatMixin {
   @Inject(
      method = {"glEnable(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$enable(int cap, CallbackInfo ci) {
      CompatGl.enable(cap, true);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glDisable(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$disable(int cap, CallbackInfo ci) {
      CompatGl.enable(cap, false);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glBlendFunc(II)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$blendFunc(int s, int d, CallbackInfo ci) {
      CompatGl.blendFunc(s, d);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glAlphaFunc(IF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$alphaFunc(int f, float ref, CallbackInfo ci) {
      CompatGl.alphaFunc(f, ref);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glDepthFunc(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$depthFunc(int f, CallbackInfo ci) {
      CompatGl.depthFunc(f);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glDepthMask(Z)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$depthMask(boolean m, CallbackInfo ci) {
      CompatGl.depthMask(m);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColorMask(ZZZZ)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$colorMask(boolean r, boolean g, boolean b, boolean a, CallbackInfo ci) {
      CompatGl.colorMask(r, g, b, a);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glCullFace(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$cullFace(int m, CallbackInfo ci) {
      CompatGl.cullFace(m);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glPolygonOffset(FF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$polygonOffset(float f, float u, CallbackInfo ci) {
      CompatGl.polygonOffset(f, u);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLogicOp(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$logicOp(int op, CallbackInfo ci) {
      CompatGl.logicOp(op);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLineWidth(F)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$lineWidth(float w, CallbackInfo ci) {
      CompatGl.lineWidth(w);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glShadeModel(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$shadeModel(int m, CallbackInfo ci) {
      CompatGl.shadeModel(m);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColorMaterial(II)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$colorMaterial(int face, int mode, CallbackInfo ci) {
      CompatGl.colorMaterial(face, mode);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glTexEnvi(III)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$texEnvi(int t, int p, int v, CallbackInfo ci) {
      CompatGl.texEnvi(t, p, v);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glTexEnvf(IIF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$texEnvf(int t, int p, float v, CallbackInfo ci) {
      CompatGl.texEnvi(t, p, (int)v);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glTexEnv(IILjava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$texEnvF(int t, int p, FloatBuffer v, CallbackInfo ci) {
      if (p == 8705 && v.remaining() >= 4) {
         int i = v.position();
         CompatGl.texEnvColor(t, v.get(i), v.get(i + 1), v.get(i + 2), v.get(i + 3));
      } else {
         CompatGl.texEnvi(t, p, (int)v.get(v.position()));
      }

      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glTexEnv(IILjava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$texEnvI(int t, int p, IntBuffer v, CallbackInfo ci) {
      CompatGl.texEnvi(t, p, v.get(v.position()));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glFogi(II)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$fogi(int p, int v, CallbackInfo ci) {
      CompatGl.fogi(p, v);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glFogf(IF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$fogf(int p, float v, CallbackInfo ci) {
      CompatGl.fogf(p, v);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glFog(ILjava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$fogF(int p, FloatBuffer v, CallbackInfo ci) {
      CompatGl.fogv(p, CompatHooks.floats(v, 4));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glFog(ILjava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$fogI(int p, IntBuffer v, CallbackInfo ci) {
      CompatGl.fogv(p, CompatHooks.floats(v, 4, p == 2918));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLight(IILjava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$lightF(int l, int p, FloatBuffer v, CallbackInfo ci) {
      CompatGl.lightv(l, p, CompatHooks.floats(v, 4));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLight(IILjava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$lightI(int l, int p, IntBuffer v, CallbackInfo ci) {
      CompatGl.lightv(l, p, CompatHooks.floats(v, 4, p >= 4608 && p <= 4610));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLightf(IIF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$lightf(int l, int p, float v, CallbackInfo ci) {
      CompatGl.lightv(l, p, new float[]{v, 0.0F, 0.0F, 0.0F});
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLighti(III)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$lighti(int l, int p, int v, CallbackInfo ci) {
      CompatGl.lightv(l, p, new float[]{v, 0.0F, 0.0F, 0.0F});
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLightModel(ILjava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$lightModelF(int p, FloatBuffer v, CallbackInfo ci) {
      CompatGl.lightModelv(p, CompatHooks.floats(v, 4));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLightModel(ILjava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$lightModelI(int p, IntBuffer v, CallbackInfo ci) {
      CompatGl.lightModelv(p, CompatHooks.floats(v, 4, p == 2899));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLightModelf(IF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$lightModelf(int p, float v, CallbackInfo ci) {
      CompatGl.lightModelv(p, new float[]{v, 0.0F, 0.0F, 0.0F});
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLightModeli(II)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$lightModeli(int p, int v, CallbackInfo ci) {
      CompatGl.lightModelv(p, new float[]{v, 0.0F, 0.0F, 0.0F});
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColor4f(FFFF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$color4f(float r, float g, float b, float a, CallbackInfo ci) {
      CompatGl.color(r, g, b, a);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColor3f(FFF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$color3f(float r, float g, float b, CallbackInfo ci) {
      CompatGl.color(r, g, b, 1.0F);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColor4d(DDDD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$color4d(double r, double g, double b, double a, CallbackInfo ci) {
      CompatGl.color((float)r, (float)g, (float)b, (float)a);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColor3d(DDD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$color3d(double r, double g, double b, CallbackInfo ci) {
      CompatGl.color((float)r, (float)g, (float)b, 1.0F);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColor4ub(BBBB)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$color4ub(byte r, byte g, byte b, byte a, CallbackInfo ci) {
      CompatGl.color(CompatHooks.ub(r), CompatHooks.ub(g), CompatHooks.ub(b), CompatHooks.ub(a));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColor3ub(BBB)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$color3ub(byte r, byte g, byte b, CallbackInfo ci) {
      CompatGl.color(CompatHooks.ub(r), CompatHooks.ub(g), CompatHooks.ub(b), 1.0F);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColor4b(BBBB)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$color4b(byte r, byte g, byte b, byte a, CallbackInfo ci) {
      CompatGl.color(CompatHooks.sb(r), CompatHooks.sb(g), CompatHooks.sb(b), CompatHooks.sb(a));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glColor3b(BBB)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$color3b(byte r, byte g, byte b, CallbackInfo ci) {
      CompatGl.color(CompatHooks.sb(r), CompatHooks.sb(g), CompatHooks.sb(b), 1.0F);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glNormal3f(FFF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$normal3f(float x, float y, float z, CallbackInfo ci) {
      CompatGl.normal(x, y, z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glNormal3d(DDD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$normal3d(double x, double y, double z, CallbackInfo ci) {
      CompatGl.normal((float)x, (float)y, (float)z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glNormal3b(BBB)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$normal3b(byte x, byte y, byte z, CallbackInfo ci) {
      CompatGl.normal(CompatHooks.sb(x), CompatHooks.sb(y), CompatHooks.sb(z));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glNormal3i(III)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$normal3i(int x, int y, int z, CallbackInfo ci) {
      CompatGl.normal((float)((2.0 * x + 1.0) / 4.294967295E9), (float)((2.0 * y + 1.0) / 4.294967295E9), (float)((2.0 * z + 1.0) / 4.294967295E9));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glTexCoord2f(FF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$texCoord2f(float s, float t, CallbackInfo ci) {
      CompatGl.texCoord(0, s, t);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glTexCoord2d(DD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$texCoord2d(double s, double t, CallbackInfo ci) {
      CompatGl.texCoord(0, (float)s, (float)t);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glBindTexture(II)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$bindTexture(int target, int name, CallbackInfo ci) {
      CompatGl.bindTexture(target, name);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glDeleteTextures(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$deleteTexture(int name, CallbackInfo ci) {
      CompatRecorder.deleteTexture(name);
   }

   @Inject(
      method = {"glDeleteTextures(Ljava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$deleteTextures(IntBuffer names, CallbackInfo ci) {
      CompatHooks.deleteTextures(names);
   }

   @Inject(
      method = {"glTexParameteri(III)V", "glTexParameterf(IIF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$texParameter(CallbackInfo ci) {
      CompatRecorder.textureChange();
   }

   @Inject(
      method = {"glTexParameter(IILjava/nio/FloatBuffer;)V", "glTexParameter(IILjava/nio/IntBuffer;)V", "glTexImage2D(IIIIIIIILjava/nio/ByteBuffer;)V", "glTexImage2D(IIIIIIIILjava/nio/DoubleBuffer;)V", "glTexImage2D(IIIIIIIILjava/nio/FloatBuffer;)V", "glTexImage2D(IIIIIIIILjava/nio/IntBuffer;)V", "glTexImage2D(IIIIIIIILjava/nio/ShortBuffer;)V", "glTexImage2D(IIIIIIIIJ)V", "glTexSubImage2D(IIIIIIIILjava/nio/ByteBuffer;)V", "glTexSubImage2D(IIIIIIIILjava/nio/DoubleBuffer;)V", "glTexSubImage2D(IIIIIIIILjava/nio/FloatBuffer;)V", "glTexSubImage2D(IIIIIIIILjava/nio/IntBuffer;)V", "glTexSubImage2D(IIIIIIIILjava/nio/ShortBuffer;)V", "glTexSubImage2D(IIIIIIIIJ)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$texImage(CallbackInfo ci) {
      CompatRecorder.textureChange();
   }

   @Inject(
      method = {"glViewport(IIII)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$viewport(int x, int y, int w, int h, CallbackInfo ci) {
      CompatGl.viewport(x, y, w, h);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glScissor(IIII)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$scissor(int x, int y, int w, int h, CallbackInfo ci) {
      CompatGl.scissor(x, y, w, h);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glMatrixMode(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$matrixMode(int mode, CallbackInfo ci) {
      CompatGl.matrixMode(mode);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glPushMatrix()V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$pushMatrix(CallbackInfo ci) {
      CompatGl.pushMatrix();
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glPopMatrix()V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$popMatrix(CallbackInfo ci) {
      CompatGl.popMatrix();
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLoadIdentity()V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$loadIdentity(CallbackInfo ci) {
      CompatGl.loadIdentity();
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLoadMatrix(Ljava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$loadMatrixF(FloatBuffer m, CallbackInfo ci) {
      CompatGl.loadMatrix(CompatHooks.floats(m, 16));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glLoadMatrix(Ljava/nio/DoubleBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$loadMatrixD(DoubleBuffer m, CallbackInfo ci) {
      CompatGl.loadMatrix(CompatHooks.floats(m, 16));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glMultMatrix(Ljava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$multMatrixF(FloatBuffer m, CallbackInfo ci) {
      CompatGl.multMatrix(CompatHooks.doubles(m));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glMultMatrix(Ljava/nio/DoubleBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$multMatrixD(DoubleBuffer m, CallbackInfo ci) {
      CompatGl.multMatrix(CompatHooks.doubles(m));
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glTranslatef(FFF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$translatef(float x, float y, float z, CallbackInfo ci) {
      CompatGl.translate(x, y, z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glTranslated(DDD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$translated(double x, double y, double z, CallbackInfo ci) {
      CompatGl.translate(x, y, z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glScalef(FFF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$scalef(float x, float y, float z, CallbackInfo ci) {
      CompatGl.scale(x, y, z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glScaled(DDD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$scaled(double x, double y, double z, CallbackInfo ci) {
      CompatGl.scale(x, y, z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glRotatef(FFFF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$rotatef(float a, float x, float y, float z, CallbackInfo ci) {
      CompatGl.rotate(a, x, y, z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glRotated(DDDD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$rotated(double a, double x, double y, double z, CallbackInfo ci) {
      CompatGl.rotate(a, x, y, z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glOrtho(DDDDDD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$ortho(double l, double r, double b, double t, double n, double f, CallbackInfo ci) {
      CompatGl.ortho(l, r, b, t, n, f);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glFrustum(DDDDDD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$frustum(double l, double r, double b, double t, double n, double f, CallbackInfo ci) {
      CompatGl.frustum(l, r, b, t, n, f);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glPushAttrib(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$pushAttrib(int mask, CallbackInfo ci) {
      CompatGl.pushAttrib(mask);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glPopAttrib()V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$popAttrib(CallbackInfo ci) {
      CompatGl.popAttrib();
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glNewList(II)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$newList(int id, int mode, CallbackInfo ci) {
      CompatRecorder.newList(id, mode);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glEndList()V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$endList(CallbackInfo ci) {
      CompatRecorder.endList();
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glCallList(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$callList(int id, CallbackInfo ci) {
      if (CompatRecorder.callList(id)) {
         ci.cancel();
      }

      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glCallLists(Ljava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$callListsI(IntBuffer ids, CallbackInfo ci) {
      CompatRecorder.callLists(ids);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glCallLists(Ljava/nio/ByteBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$callListsB(ByteBuffer ids, CallbackInfo ci) {
      CompatHooks.callLists(ids);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glCallLists(Ljava/nio/ShortBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$callListsS(ShortBuffer ids, CallbackInfo ci) {
      CompatHooks.callLists(ids);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glDeleteLists(II)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$deleteLists(int first, int range, CallbackInfo ci) {
      CompatRecorder.deleteLists(first, range);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glDrawArrays(III)V", "glDrawElements(ILjava/nio/ByteBuffer;)V", "glDrawElements(ILjava/nio/IntBuffer;)V", "glDrawElements(ILjava/nio/ShortBuffer;)V", "glDrawElements(IIIJ)V", "glDrawElements(IIILjava/nio/ByteBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$draw(CallbackInfo ci) {
      CompatRecorder.glDraw();
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glBegin(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$begin(int mode, CallbackInfo ci) {
      CompatRecorder.glBegin(mode);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glEnd()V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$end(CallbackInfo ci) {
      CompatRecorder.glEnd();
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glVertex3f(FFF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$vertex3f(float x, float y, float z, CallbackInfo ci) {
      CompatRecorder.vertex(x, y, z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glVertex3d(DDD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$vertex3d(double x, double y, double z, CallbackInfo ci) {
      CompatRecorder.vertex((float)x, (float)y, (float)z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glVertex3i(III)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$vertex3i(int x, int y, int z, CallbackInfo ci) {
      CompatRecorder.vertex(x, y, z);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glVertex2f(FF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$vertex2f(float x, float y, CallbackInfo ci) {
      CompatRecorder.vertex(x, y, 0.0F);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glVertex2d(DD)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$vertex2d(double x, double y, CallbackInfo ci) {
      CompatRecorder.vertex((float)x, (float)y, 0.0F);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glVertex2i(II)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$vertex2i(int x, int y, CallbackInfo ci) {
      CompatRecorder.vertex(x, y, 0.0F);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glVertex4f(FFFF)V", "glVertex4d(DDDD)V", "glVertex4i(IIII)V", "glArrayElement(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$vertexOther(CallbackInfo ci) {
      CompatRecorder.vertexOther();
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glClear(I)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$clear(int mask, CallbackInfo ci) {
      CompatRecorder.glClear(mask);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glClearColor(FFFF)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$clearColor(float r, float g, float b, float a, CallbackInfo ci) {
      CompatGl.clearColor(r, g, b, a);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glClearDepth(D)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$clearDepth(double depth, CallbackInfo ci) {
      CompatGl.clearDepth(depth);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glCopyTexSubImage2D(IIIIIIII)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$copyTexSubImage2D(int target, int level, int xoffset, int yoffset, int x, int y, int width, int height, CallbackInfo ci) {
      CompatRecorder.glCopyTexSubImage2D(target, level, xoffset, yoffset, x, y, width, height);
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glCopyTexImage2D(IIIIIIII)V", "glCopyTexSubImage1D(IIIIII)V", "glCopyTexImage1D(IIIIIII)V", "glReadPixels(IIIIIILjava/nio/ByteBuffer;)V", "glReadPixels(IIIIIILjava/nio/DoubleBuffer;)V", "glReadPixels(IIIIIILjava/nio/FloatBuffer;)V", "glReadPixels(IIIIIILjava/nio/IntBuffer;)V", "glReadPixels(IIIIIILjava/nio/ShortBuffer;)V", "glReadPixels(IIIIIIJ)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$barrier(CallbackInfo ci) {
      CompatRecorder.barrier();
      CompatHooks.off(ci);
   }

   @Inject(
      method = {"glGetTexImage(IIIILjava/nio/ByteBuffer;)V", "glGetTexImage(IIIILjava/nio/DoubleBuffer;)V", "glGetTexImage(IIIILjava/nio/FloatBuffer;)V", "glGetTexImage(IIIILjava/nio/IntBuffer;)V", "glGetTexImage(IIIILjava/nio/ShortBuffer;)V", "glGetTexImage(IIIIJ)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$texRead(CallbackInfo ci) {
      CompatRecorder.barrier();
   }

   @Inject(
      method = {"glGetFloat(ILjava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$getFloat(int pname, FloatBuffer params, CallbackInfo ci) {
      if (CompatGl.glOff && CompatGl.getFloat(pname, params)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glGetInteger(ILjava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$getInteger(int pname, IntBuffer params, CallbackInfo ci) {
      if (CompatGl.glOff && CompatGl.getInteger(pname, params)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glGetError()I"},
      at = {@At("HEAD")},
      cancellable = true,
      require = 0,
      remap = false
   )
   private static void aetheris$getError(CallbackInfoReturnable<Integer> cir) {
      if (CompatGl.glOff) {
         cir.setReturnValue(0);
      }
   }
}
