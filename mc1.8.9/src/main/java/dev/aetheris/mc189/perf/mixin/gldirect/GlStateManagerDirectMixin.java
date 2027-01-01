package dev.aetheris.mc189.perf.mixin.gldirect;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.compat.CompatGl;
import dev.aetheris.mc189.perf.GlDirect;
import dev.aetheris.mc189.perf.GlMatrixSteps;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_37925375;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_37925375.class},
   priority = 999
)
public abstract class GlStateManagerDirectMixin {
   @Overwrite
   public static void m_55305366() {
      if (GlDirect.AB && GlDirect.abOld) {
         GL11.glPushMatrix();
      } else if (!GlMatrixSteps.pushMatrix()) {
         if (GlDirect.COMPAT && CompatGl.glOff) {
            CompatGl.pushMatrix();
         } else {
            GL11.glPushMatrix();
         }
      }
   }

   @Overwrite
   public static void m_23590488() {
      if (GlDirect.AB && GlDirect.abOld) {
         GL11.glPopMatrix();
      } else if (!GlMatrixSteps.popMatrix()) {
         if (GlDirect.COMPAT && CompatGl.glOff) {
            CompatGl.popMatrix();
         } else {
            GL11.glPopMatrix();
         }
      }
   }

   @Overwrite
   public static void m_36201038(float x, float y, float z) {
      if (GlDirect.AB && GlDirect.abOld) {
         GL11.glTranslatef(x, y, z);
      } else if (!GlMatrixSteps.translate(x, y, z)) {
         if (GlDirect.COMPAT && CompatGl.glOff) {
            CompatGl.translate(x, y, z);
         } else {
            GL11.glTranslatef(x, y, z);
         }
      }
   }

   @Overwrite
   public static void m_89474766(double x, double y, double z) {
      if (GlDirect.AB && GlDirect.abOld) {
         GL11.glTranslated(x, y, z);
      } else if (!GlMatrixSteps.translate(x, y, z)) {
         if (GlDirect.COMPAT && CompatGl.glOff) {
            CompatGl.translate(x, y, z);
         } else {
            GL11.glTranslated(x, y, z);
         }
      }
   }

   @Overwrite
   public static void m_77345436(float x, float y, float z) {
      if (GlDirect.AB && GlDirect.abOld) {
         GL11.glScalef(x, y, z);
      } else if (!GlMatrixSteps.scale(x, y, z)) {
         if (GlDirect.COMPAT && CompatGl.glOff) {
            CompatGl.scale(x, y, z);
         } else {
            GL11.glScalef(x, y, z);
         }
      }
   }

   @Overwrite
   public static void m_55521633(double x, double y, double z) {
      if (GlDirect.AB && GlDirect.abOld) {
         GL11.glScaled(x, y, z);
      } else if (!GlMatrixSteps.scale(x, y, z)) {
         if (GlDirect.COMPAT && CompatGl.glOff) {
            CompatGl.scale(x, y, z);
         } else {
            GL11.glScaled(x, y, z);
         }
      }
   }

   @Overwrite
   public static void m_51248307(float angle, float x, float y, float z) {
      if (GlDirect.AB && GlDirect.abOld) {
         GL11.glRotatef(angle, x, y, z);
      } else if (!GlMatrixSteps.rotate(angle, x, y, z)) {
         if (GlDirect.COMPAT && CompatGl.glOff) {
            CompatGl.rotate(angle, x, y, z);
         } else {
            GL11.glRotatef(angle, x, y, z);
         }
      }
   }

   @Overwrite
   public static void m_76931806(int mode) {
      if (GlDirect.AB && GlDirect.abOld) {
         GL11.glMatrixMode(mode);
      } else if (!GlMatrixSteps.matrixMode(mode)) {
         if (GlDirect.COMPAT && CompatGl.glOff) {
            CompatGl.matrixMode(mode);
         } else {
            GL11.glMatrixMode(mode);
         }
      }
   }

   @Overwrite
   public static void m_89802155() {
      if (GlDirect.AB && GlDirect.abOld) {
         GL11.glLoadIdentity();
      } else if (!GlMatrixSteps.loadIdentity()) {
         if (GlDirect.COMPAT && CompatGl.glOff) {
            CompatGl.loadIdentity();
         } else {
            GL11.glLoadIdentity();
         }
      }
   }

   @Inject(
      method = {"multMatrix"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$mult(FloatBuffer m, CallbackInfo ci) {
      if (!GlDirect.AB || !GlDirect.abOld) {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.multMatrix(m);
            ci.cancel();
         } else {
            if (GlDirect.MATRICES) {
               GlMatrixSteps.unmodelled();
            }
         }
      }
   }

   @Inject(
      method = {"ortho"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$ortho(double l, double r, double b, double t, double n, double f, CallbackInfo ci) {
      if (!GlDirect.AB || !GlDirect.abOld) {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.abort("ortho");
            ci.cancel();
         } else {
            if (GlDirect.MATRICES) {
               GlMatrixSteps.unmodelled();
            }
         }
      }
   }

   @Inject(
      method = {"callList"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$callList(int list, CallbackInfo ci) {
      if (!GlDirect.directIdle()) {
         EntityCapture c;
         if (GlDirect.ARC && (c = EntityCapture.recording()) != null) {
            c.abort("display list");
            ci.cancel();
         }
      }
   }

   @Redirect(
      method = {"color(FFFF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V",
         remap = false
      )}
   )
   private static void aetheris$glColor(float r, float g, float b, float a) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glColor4f(r, g, b, a);
      } else {
         CompatGl.color(r, g, b, a);
      }
   }

   @Redirect(
      method = {"bindTexture"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glBindTexture(II)V",
         remap = false
      )}
   )
   private static void aetheris$glBindTexture(int target, int name) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glBindTexture(target, name);
      } else {
         CompatGl.bindTexture(target, name);
      }
   }

   @Redirect(
      method = {"depthMask"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glDepthMask(Z)V",
         remap = false
      )}
   )
   private static void aetheris$glDepthMask(boolean mask) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glDepthMask(mask);
      } else {
         CompatGl.depthMask(mask);
      }
   }

   @Redirect(
      method = {"depthFunc"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glDepthFunc(I)V",
         remap = false
      )}
   )
   private static void aetheris$glDepthFunc(int func) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glDepthFunc(func);
      } else {
         CompatGl.depthFunc(func);
      }
   }

   @Redirect(
      method = {"alphaFunc"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glAlphaFunc(IF)V",
         remap = false
      )}
   )
   private static void aetheris$glAlphaFunc(int func, float ref) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glAlphaFunc(func, ref);
      } else {
         CompatGl.alphaFunc(func, ref);
      }
   }

   @Redirect(
      method = {"cullFace"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glCullFace(I)V",
         remap = false
      )}
   )
   private static void aetheris$glCullFace(int mode) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glCullFace(mode);
      } else {
         CompatGl.cullFace(mode);
      }
   }

   @Redirect(
      method = {"blendFunc"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/lwjgl/opengl/GL11;glBlendFunc(II)V",
         remap = false
      )}
   )
   private static void aetheris$glBlendFunc(int src, int dst) {
      if (!GlDirect.COMPAT || !CompatGl.glOff || GlDirect.AB && GlDirect.abOld) {
         GL11.glBlendFunc(src, dst);
      } else {
         CompatGl.blendFunc(src, dst);
      }
   }
}
