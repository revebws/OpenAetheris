package dev.aetheris.mc189.perf.mixin.arcentity;

import dev.aetheris.mc189.arc.EntityCapture;
import dev.aetheris.mc189.arc.TextureMirror;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerArcEntityMixin {
   @Inject(
      method = {"color(FFFF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcColor(float r, float g, float b, float a, CallbackInfo ci) {
      if (EntityCapture.MAIN.capturing) {
         EntityCapture.MAIN.color(r, g, b, a);
      }

      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"bindTexture"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcBind(int texture, CallbackInfo ci) {
      EntityCapture.MAIN.glBound(texture);
      if (EntityCapture.glOff) {
         TextureMirror.glBind(texture);
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableTexture2D"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcNoTexture(CallbackInfo ci) {
      if (EntityCapture.MAIN.capturing) {
         EntityCapture.MAIN.abort("texturing or lightmap off");
      }

      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"setActiveTexture"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcActiveTexture(int unit, CallbackInfo ci) {
      EntityCapture.MAIN.activeTexture = unit;
      if (EntityCapture.glOff) {
         TextureMirror.glUnit(unit);
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableBlend"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcBlendOn(CallbackInfo ci) {
      EntityCapture.MAIN.blend = true;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableBlend"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcBlendOff(CallbackInfo ci) {
      EntityCapture.MAIN.blend = false;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"blendFunc"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcBlendFunc(int src, int dst, CallbackInfo ci) {
      EntityCapture.MAIN.blendFactors(src, dst);
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"tryBlendFuncSeparate"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcBlendFuncSeparate(int src, int dst, int srcAlpha, int dstAlpha, CallbackInfo ci) {
      EntityCapture.MAIN.blendFactors(src, dst, srcAlpha << 16 | dstAlpha);
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"depthMask"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcDepthMask(boolean mask, CallbackInfo ci) {
      EntityCapture.MAIN.depthMask = mask;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"depthFunc"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcDepthFunc(int func, CallbackInfo ci) {
      EntityCapture.MAIN.depthFunc = func;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableLighting"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcLightingOn(CallbackInfo ci) {
      EntityCapture.MAIN.lighting = true;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableLighting"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcLightingOff(CallbackInfo ci) {
      EntityCapture.MAIN.lighting = false;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableAlpha"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcAlphaOn(CallbackInfo ci) {
      EntityCapture.MAIN.alphaTest = true;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableAlpha"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcAlphaOff(CallbackInfo ci) {
      EntityCapture.MAIN.alphaTest = false;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"enableCull"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcCullOn(CallbackInfo ci) {
      EntityCapture.MAIN.cull = true;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"disableCull"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private static void aetheris$arcCullOff(CallbackInfo ci) {
      EntityCapture.MAIN.cull = false;
      if (EntityCapture.glOff) {
         ci.cancel();
      }
   }
}
