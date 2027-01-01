package dev.aetheris.mc1710.perf.mixin.glcount;

import dev.aetheris.mc1710.perf.diag.GlCount;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.ShortBuffer;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {GL11.class},
   remap = false
)
public abstract class GL11CountMixin {
   @Inject(
      method = {"glCallList(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count0(int a, CallbackInfo ci) {
      GlCount.COUNTS[0]++;
   }

   @Inject(
      method = {"glCallLists(Ljava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false,
      cancellable = true
   )
   private static void aetheris$count1(IntBuffer b, CallbackInfo ci) {
      GlCount.COUNTS[1]++;
      GlCount.COUNTS[2] = GlCount.COUNTS[2] + b.remaining();
      if (GlCount.SKIP_LISTS) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"glDrawArrays(III)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count2(int a, int b, int c, CallbackInfo ci) {
      GlCount.COUNTS[3]++;
   }

   @Inject(
      method = {"glDrawElements(ILjava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count3(int a, IntBuffer b, CallbackInfo ci) {
      GlCount.COUNTS[4]++;
   }

   @Inject(
      method = {"glDrawElements(ILjava/nio/ShortBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count4(int a, ShortBuffer b, CallbackInfo ci) {
      GlCount.COUNTS[4]++;
   }

   @Inject(
      method = {"glBegin(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count5(int a, CallbackInfo ci) {
      GlCount.COUNTS[5]++;
   }

   @Inject(
      method = {"glBindTexture(II)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count6(int a, int b, CallbackInfo ci) {
      GlCount.COUNTS[6]++;
   }

   @Inject(
      method = {"glEnable(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count7(int a, CallbackInfo ci) {
      GlCount.COUNTS[7]++;
   }

   @Inject(
      method = {"glDisable(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count8(int a, CallbackInfo ci) {
      GlCount.COUNTS[8]++;
   }

   @Inject(
      method = {"glBlendFunc(II)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count9(int a, int b, CallbackInfo ci) {
      GlCount.COUNTS[9]++;
   }

   @Inject(
      method = {"glAlphaFunc(IF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count10(int a, float b, CallbackInfo ci) {
      GlCount.COUNTS[10]++;
   }

   @Inject(
      method = {"glDepthMask(Z)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count11(boolean a, CallbackInfo ci) {
      GlCount.COUNTS[11]++;
   }

   @Inject(
      method = {"glColor4f(FFFF)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count12(float a, float b, float c, float d, CallbackInfo ci) {
      GlCount.COUNTS[12]++;
   }

   @Inject(
      method = {"glShadeModel(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count13(int a, CallbackInfo ci) {
      GlCount.COUNTS[13]++;
   }

   @Inject(
      method = {"glPushMatrix()V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count14(CallbackInfo ci) {
      GlCount.COUNTS[14]++;
   }

   @Inject(
      method = {"glPopMatrix()V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count15(CallbackInfo ci) {
      GlCount.COUNTS[15]++;
   }

   @Inject(
      method = {"glTexSubImage2D(IIIIIIIILjava/nio/IntBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count16(int a, int b, int c, int d, int e, int f, int g, int h, IntBuffer i, CallbackInfo ci) {
      GlCount.COUNTS[16]++;
   }

   @Inject(
      method = {"glTexSubImage2D(IIIIIIIILjava/nio/ByteBuffer;)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count17(int a, int b, int c, int d, int e, int f, int g, int h, ByteBuffer i, CallbackInfo ci) {
      GlCount.COUNTS[16]++;
   }

   @Inject(
      method = {"glNewList(II)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count18(int a, int b, CallbackInfo ci) {
      GlCount.COUNTS[17]++;
   }

   @Inject(
      method = {"glEnableClientState(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count19(int a, CallbackInfo ci) {
      GlCount.COUNTS[18]++;
   }

   @Inject(
      method = {"glDisableClientState(I)V"},
      at = {@At("HEAD")},
      require = 0,
      remap = false
   )
   private static void aetheris$count20(int a, CallbackInfo ci) {
      GlCount.COUNTS[18]++;
   }
}
