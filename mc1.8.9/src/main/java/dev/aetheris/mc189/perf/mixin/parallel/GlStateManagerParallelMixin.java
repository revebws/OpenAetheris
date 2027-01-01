package dev.aetheris.mc189.perf.mixin.parallel;

import dev.aetheris.mc189.arc.ParallelEntities;
import java.nio.FloatBuffer;
import net.minecraft.unmapped.C_37925375;
import net.minecraft.unmapped.C_37925375.C_64498466;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
   value = {C_37925375.class},
   priority = 900
)
public abstract class GlStateManagerParallelMixin {
   @Inject(
      method = {"disableAlpha"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableAlpha(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(1)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableAlpha"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableAlpha(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(2)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"alphaFunc"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parAlphaFunc(int func, float ref, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op2(3, func, Float.floatToRawIntBits(ref))) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableLighting"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableLighting(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(4)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableLighting"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableLighting(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(5)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableLight"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableLight(int light, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op1(6, light)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableLight"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableLight(int light, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op1(7, light)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableColorMaterial"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableColorMaterial(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(8)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableColorMaterial"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableColorMaterial(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(9)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"colorMaterial"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parColorMaterial(int face, int mode, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op2(10, face, mode)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableDepth"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableDepth(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(11)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableDepth"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableDepth(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(12)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"depthFunc"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDepthFunc(int func, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op1(13, func)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"depthMask"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDepthMask(boolean mask, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op1(14, mask ? 1 : 0)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableBlend"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableBlend(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(15)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableBlend"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableBlend(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(16)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"blendFunc"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parBlendFunc(int src, int dst, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op2(17, src, dst)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"tryBlendFuncSeparate"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parTryBlendFuncSeparate(int src, int dst, int srcAlpha, int dstAlpha, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op4(18, src, dst, srcAlpha, dstAlpha)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableFog"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableFog(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(19)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableFog"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableFog(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(20)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableCull"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableCull(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(21)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableCull"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableCull(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(22)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"cullFace"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parCullFace(int mode, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op1(23, mode)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enablePolygonOffset"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnablePolygonOffset(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(24)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disablePolygonOffset"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisablePolygonOffset(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(25)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"doPolygonOffset"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDoPolygonOffset(float factor, float units, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op2(26, Float.floatToRawIntBits(factor), Float.floatToRawIntBits(units))) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"setActiveTexture"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parSetActiveTexture(int unit, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op1(27, unit)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableTexture2D"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableTexture2D(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(28)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableTexture2D"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableTexture2D(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(29)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"bindTexture"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parBindTexture(int texture, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op1(30, texture)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableNormalize"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableNormalize(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(31)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableNormalize"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableNormalize(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(32)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"shadeModel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parShadeModel(int mode, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op1(33, mode)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableRescaleNormal"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parEnableRescaleNormal(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(34)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableRescaleNormal"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parDisableRescaleNormal(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(35)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"colorMask"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parColorMask(boolean r, boolean g, boolean b, boolean a, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op4(36, r ? 1 : 0, g ? 1 : 0, b ? 1 : 0, a ? 1 : 0)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"color(FFFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parColor4(float r, float g, float b, float a, CallbackInfo ci) {
      if (ParallelEntities.window
         && ParallelEntities.op4(37, Float.floatToRawIntBits(r), Float.floatToRawIntBits(g), Float.floatToRawIntBits(b), Float.floatToRawIntBits(a))) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"color(FFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parColor3(float r, float g, float b, CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op3(38, Float.floatToRawIntBits(r), Float.floatToRawIntBits(g), Float.floatToRawIntBits(b))) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"resetColor"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$parResetColor(CallbackInfo ci) {
      if (ParallelEntities.window && ParallelEntities.op0(39)) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"pushAttrib"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefusePushAttrib(CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"popAttrib"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefusePopAttrib(CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"setFog"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseSetFog(int mode, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"setFogDensity"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseSetFogDensity(float v, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"setFogStart"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseSetFogStart(float v, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"setFogEnd"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseSetFogEnd(float v, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"enableColorLogic"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseEnableColorLogic(CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"disableColorLogic"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseDisableColorLogic(CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"colorLogicOp"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseColorLogicOp(int op, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"enableTexGenCoord"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseEnableTexGenCoord(C_64498466 t, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"disableTexGenCoord"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseDisableTexGenCoord(C_64498466 t, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"texGen(Lnet/minecraft/client/renderer/GlStateManager$TexGen;I)V"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseTexGen(C_64498466 t, int p, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"texGen(Lnet/minecraft/client/renderer/GlStateManager$TexGen;ILjava/nio/FloatBuffer;)V"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseTexGen3(C_64498466 t, int p, FloatBuffer b, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"deleteTexture"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseDeleteTexture(int texture, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"viewport"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseViewport(int x, int y, int w, int h, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"clearDepth"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseClearDepth(double d, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"clearColor"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseClearColor(float r, float g, float b, float a, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"clear"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseClear(int mask, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"getFloat"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseGetFloat(int pname, FloatBuffer b, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"generateTexture"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parRefuseGenerate(CallbackInfoReturnable<Integer> cir) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }
}
