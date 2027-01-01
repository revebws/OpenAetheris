package dev.aetheris.mc189.perf.mixin.d3d11frame;

import dev.aetheris.mc189.arc.ArcFrame;
import dev.aetheris.mc189.arc.ArcTerrainBridge;
import dev.aetheris.mc189.arc.EntityCapture;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerD3d11FrameMixin {
   @Inject(
      method = {"clear"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11FrameClear(int mask, CallbackInfo ci) {
      if (ArcFrame.replaced) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"alphaFunc"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11AlphaFunc(int func, float ref, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ArcTerrainBridge.alphaRef = ref;
         ci.cancel();
      }
   }

   @Inject(
      method = {"setFog"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11FogMode(int mode, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ArcTerrainBridge.fogMode = mode;
         ci.cancel();
      }
   }

   @Inject(
      method = {"setFogStart"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11FogStart(float v, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ArcTerrainBridge.fogStart = v;
         ci.cancel();
      }
   }

   @Inject(
      method = {"setFogEnd"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11FogEnd(float v, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ArcTerrainBridge.fogEnd = v;
         ci.cancel();
      }
   }

   @Inject(
      method = {"setFogDensity"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11FogDensity(float v, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ArcTerrainBridge.fogDensity = v;
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableFog", "disableFog", "enableColorMaterial", "disableColorMaterial", "enableDepth", "disableDepth", "enablePolygonOffset", "disablePolygonOffset", "enableColorLogic", "disableColorLogic", "enableTexture2D", "enableNormalize", "disableNormalize", "enableRescaleNormal", "disableRescaleNormal", "pushAttrib", "popAttrib"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11State(CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableLight", "disableLight", "cullFace", "colorLogicOp", "shadeModel"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11StateI(int value, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"depthFunc"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11DepthFunc(int func, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         EntityCapture.MAIN.depthFunc = func;
         ci.cancel();
      }
   }

   @Inject(
      method = {"colorMaterial"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11ColorMaterial(int face, int mode, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"doPolygonOffset"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11PolygonOffset(float factor, float units, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"viewport"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11Viewport(int x, int y, int w, int h, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"colorMask"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$d3d11ColorMask(boolean r, boolean g, boolean b, boolean a, CallbackInfo ci) {
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }
}
