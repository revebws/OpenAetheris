package dev.aetheris.mc189.perf.mixin.matrices;

import dev.aetheris.mc189.perf.GlDirect;
import dev.aetheris.mc189.perf.matrix.MatrixMirror;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerMatrixMixin {
   @Inject(
      method = {"matrixMode"},
      at = {@At("HEAD")}
   )
   private static void aetheris$matrixMode(int mode, CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         if (MatrixMirror.recording) {
            MatrixMirror.matrixMode(mode);
         } else {
            MatrixMirror.valid = false;
         }
      }
   }

   @Inject(
      method = {"loadIdentity"},
      at = {@At("HEAD")}
   )
   private static void aetheris$loadIdentity(CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         if (MatrixMirror.recording) {
            MatrixMirror.loadIdentity();
         } else {
            MatrixMirror.valid = false;
         }
      }
   }

   @Inject(
      method = {"translate(FFF)V"},
      at = {@At("HEAD")}
   )
   private static void aetheris$translate(float x, float y, float z, CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         if (MatrixMirror.recording) {
            MatrixMirror.translate(x, y, z);
         } else {
            MatrixMirror.valid = false;
         }
      }
   }

   @Inject(
      method = {"translate(DDD)V"},
      at = {@At("HEAD")}
   )
   private static void aetheris$translate(double x, double y, double z, CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         if (MatrixMirror.recording) {
            MatrixMirror.translate(x, y, z);
         } else {
            MatrixMirror.valid = false;
         }
      }
   }

   @Inject(
      method = {"scale(FFF)V"},
      at = {@At("HEAD")}
   )
   private static void aetheris$scale(float x, float y, float z, CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         if (MatrixMirror.recording) {
            MatrixMirror.scale(x, y, z);
         } else {
            MatrixMirror.valid = false;
         }
      }
   }

   @Inject(
      method = {"scale(DDD)V"},
      at = {@At("HEAD")}
   )
   private static void aetheris$scale(double x, double y, double z, CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         if (MatrixMirror.recording) {
            MatrixMirror.scale(x, y, z);
         } else {
            MatrixMirror.valid = false;
         }
      }
   }

   @Inject(
      method = {"rotate"},
      at = {@At("HEAD")}
   )
   private static void aetheris$rotate(float angle, float x, float y, float z, CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         if (MatrixMirror.recording) {
            MatrixMirror.rotate(angle, x, y, z);
         } else {
            MatrixMirror.valid = false;
         }
      }
   }

   @Inject(
      method = {"pushMatrix"},
      at = {@At("HEAD")}
   )
   private static void aetheris$push(CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         aetheris$unmodelled(ci);
      }
   }

   @Inject(
      method = {"popMatrix"},
      at = {@At("HEAD")}
   )
   private static void aetheris$pop(CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         aetheris$unmodelled(ci);
      }
   }

   @Inject(
      method = {"ortho"},
      at = {@At("HEAD")}
   )
   private static void aetheris$ortho(double l, double r, double b, double t, double n, double f, CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         aetheris$unmodelled(ci);
      }
   }

   @Inject(
      method = {"multMatrix"},
      at = {@At("HEAD")}
   )
   private static void aetheris$mult(FloatBuffer matrix, CallbackInfo ci) {
      if (!GlDirect.AB || GlDirect.abOld) {
         aetheris$unmodelled(ci);
      }
   }

   private static void aetheris$unmodelled(CallbackInfo ci) {
      if (MatrixMirror.recording) {
         MatrixMirror.abort();
      } else {
         MatrixMirror.valid = false;
      }
   }
}
