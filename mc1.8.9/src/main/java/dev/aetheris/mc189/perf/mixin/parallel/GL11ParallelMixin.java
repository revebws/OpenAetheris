package dev.aetheris.mc189.perf.mixin.parallel;

import dev.aetheris.mc189.arc.ParallelEntities;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {GL11.class},
   priority = 900,
   remap = false
)
public abstract class GL11ParallelMixin {
   @Inject(
      method = {"glEnable(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parEnable0(int cap, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glDisable(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parDisable1(int cap, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glBindTexture(II)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parBindTexture2(int target, int texture, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glTexParameteri(III)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parTexParameteri3(int target, int pname, int param, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glTexParameterf(IIF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parTexParameterf4(int target, int pname, float param, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glTexEnvi(III)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parTexEnvi5(int target, int pname, int param, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glTexEnvf(IIF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parTexEnvf6(int target, int pname, float param, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glCallList(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parCallList7(int list, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glNewList(II)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parNewList8(int list, int mode, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glBegin(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parBegin9(int mode, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glDrawArrays(III)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parDrawArrays10(int mode, int first, int count, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glColor4f(FFFF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parColor4f11(float r, float g, float b, float a, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glNormal3f(FFF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parNormal3f12(float x, float y, float z, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glPushMatrix()V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parPushMatrix13(CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glPopMatrix()V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parPopMatrix14(CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glTranslatef(FFF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parTranslatef15(float x, float y, float z, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glRotatef(FFFF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parRotatef16(float a, float x, float y, float z, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glScalef(FFF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parScalef17(float x, float y, float z, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glBlendFunc(II)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parBlendFunc18(int s, int d, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glAlphaFunc(IF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parAlphaFunc19(int f, float r, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glDepthMask(Z)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parDepthMask20(boolean m, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glDepthFunc(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parDepthFunc21(int f, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glCullFace(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parCullFace22(int m, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glMatrixMode(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parMatrixMode23(int m, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glColorMask(ZZZZ)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$parColorMask24(boolean r, boolean g, boolean b, boolean a, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }
}
