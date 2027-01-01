package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.EntityCapture;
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
public abstract class GL11D3d11FrameMixin {
   @Inject(
      method = {"glLoadIdentity", "glPushMatrix", "glPopMatrix"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$d3d11Matrix(CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glMatrixMode", "glCallList"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$d3d11MatrixI(int value, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glTranslatef", "glScalef", "glNormal3f"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$d3d11Fff(float x, float y, float z, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glTranslated", "glScaled"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$d3d11Ddd(double x, double y, double z, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glRotatef"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$d3d11Rotate(float angle, float x, float y, float z, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glMultMatrix(Ljava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$d3d11MultMatrix(FloatBuffer m, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glFog(ILjava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$d3d11FogColour(int pname, FloatBuffer params, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glFogi"},
      at = {@At("HEAD")},
      cancellable = true,
      remap = false
   )
   private static void aetheris$d3d11Fogi(int pname, int param, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }
}
