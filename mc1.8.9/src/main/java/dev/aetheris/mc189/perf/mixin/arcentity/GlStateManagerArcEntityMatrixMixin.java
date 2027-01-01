package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.perf.GlDirect;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerArcEntityMatrixMixin {
   @Inject(
      method = {"pushMatrix"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcPush(CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.push();
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"popMatrix"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcPop(CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.pop();
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"translate(FFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcTranslate(float x, float y, float z, CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.translate(x, y, z);
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"translate(DDD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcTranslate(double x, double y, double z, CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.translate(x, y, z);
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"scale(FFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcScale(float x, float y, float z, CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.scale(x, y, z);
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"scale(DDD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcScale(double x, double y, double z, CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.scale(x, y, z);
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"rotate"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcRotate(float angle, float x, float y, float z, CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.rotate(angle, x, y, z);
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"multMatrix"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcMult(FloatBuffer m, CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.multMatrix(m);
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"matrixMode"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcMatrixMode(int mode, CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.matrixMode(mode);
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"loadIdentity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcLoadIdentity(CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.loadIdentity();
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"ortho"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcOrtho(double l, double r, double b, double t, double n, double f, CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.abort("ortho");
            ci.cancel();
         }
      }
   }

   @Inject(
      method = {"callList"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcCallList(int list, CallbackInfo ci) {
      if (!GlDirect.oldIdle()) {
         EntityCapture c = EntityCapture.recording();
         if (c != null) {
            c.abort("display list");
            ci.cancel();
         }
      }
   }
}
