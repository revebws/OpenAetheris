package dev.aetheris.mc1710.perf.mixin.matrices;

import dev.aetheris.mc1710.perf.matrix.MatrixMirror;
import java.nio.DoubleBuffer;
import java.nio.FloatBuffer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {GL11.class},
   remap = false
)
public abstract class GL11MatrixMixin {
   @Inject(
      method = {"glViewport(IIII)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$viewport(int x, int y, int width, int height, CallbackInfo ci) {
      MatrixMirror.viewport(x, y, width, height);
   }

   @Inject(
      method = {"glMatrixMode(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$matrixMode(int mode, CallbackInfo ci) {
      MatrixMirror.matrixMode(mode);
   }

   @Inject(
      method = {"glLoadIdentity()V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$loadIdentity(CallbackInfo ci) {
      if (MatrixMirror.recording) {
         MatrixMirror.loadIdentity();
      } else {
         MatrixMirror.changed();
      }
   }

   @Inject(
      method = {"glTranslatef(FFF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$translatef(float x, float y, float z, CallbackInfo ci) {
      if (MatrixMirror.recording) {
         MatrixMirror.translate(x, y, z);
      } else {
         MatrixMirror.changed();
      }
   }

   @Inject(
      method = {"glTranslated(DDD)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$translated(double x, double y, double z, CallbackInfo ci) {
      if (MatrixMirror.recording) {
         MatrixMirror.translate(x, y, z);
      } else {
         MatrixMirror.changed();
      }
   }

   @Inject(
      method = {"glScalef(FFF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$scalef(float x, float y, float z, CallbackInfo ci) {
      if (MatrixMirror.recording) {
         MatrixMirror.scale(x, y, z);
      } else {
         MatrixMirror.changed();
      }
   }

   @Inject(
      method = {"glScaled(DDD)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$scaled(double x, double y, double z, CallbackInfo ci) {
      if (MatrixMirror.recording) {
         MatrixMirror.scale(x, y, z);
      } else {
         MatrixMirror.changed();
      }
   }

   @Inject(
      method = {"glRotatef(FFFF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$rotatef(float angle, float x, float y, float z, CallbackInfo ci) {
      if (MatrixMirror.recording) {
         MatrixMirror.rotate(angle, x, y, z);
      } else {
         MatrixMirror.changed();
      }
   }

   @Inject(
      method = {"glRotated(DDDD)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$rotated(double angle, double x, double y, double z, CallbackInfo ci) {
      if (MatrixMirror.recording) {
         MatrixMirror.rotate(angle, x, y, z);
      } else {
         MatrixMirror.changed();
      }
   }

   @Inject(
      method = {"glPushMatrix()V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$push(CallbackInfo ci) {
      MatrixMirror.push();
   }

   @Inject(
      method = {"glPopMatrix()V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$pop(CallbackInfo ci) {
      MatrixMirror.pop();
   }

   @Inject(
      method = {"glOrtho(DDDDDD)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$ortho(double l, double r, double b, double t, double n, double f, CallbackInfo ci) {
      MatrixMirror.unmodelled();
   }

   @Inject(
      method = {"glFrustum(DDDDDD)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$frustum(double l, double r, double b, double t, double n, double f, CallbackInfo ci) {
      MatrixMirror.unmodelled();
   }

   @Inject(
      method = {"glLoadMatrix(Ljava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$loadMatrixf(FloatBuffer m, CallbackInfo ci) {
      MatrixMirror.unmodelled();
   }

   @Inject(
      method = {"glLoadMatrix(Ljava/nio/DoubleBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$loadMatrixd(DoubleBuffer m, CallbackInfo ci) {
      MatrixMirror.unmodelled();
   }

   @Inject(
      method = {"glMultMatrix(Ljava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$multMatrixf(FloatBuffer m, CallbackInfo ci) {
      if (!MatrixMirror.inPerspective) {
         MatrixMirror.unmodelled();
      }
   }

   @Inject(
      method = {"glMultMatrix(Ljava/nio/DoubleBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$multMatrixd(DoubleBuffer m, CallbackInfo ci) {
      MatrixMirror.unmodelled();
   }
}
