package dev.aetheris.mc189.perf.mixin.cloudcull;

import dev.aetheris.mc189.perf.clouds.CloudCull;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerCloudCullMixin {
   @Inject(
      method = {"enableAlpha"},
      at = {@At("HEAD")}
   )
   private static void aetheris$cloudAlphaOn(CallbackInfo ci) {
      CloudCull.alphaSeen = true;
      CloudCull.alphaOn = true;
   }

   @Inject(
      method = {"disableAlpha"},
      at = {@At("HEAD")}
   )
   private static void aetheris$cloudAlphaOff(CallbackInfo ci) {
      CloudCull.alphaSeen = true;
      CloudCull.alphaOn = false;
   }

   @Inject(
      method = {"enableFog"},
      at = {@At("RETURN")}
   )
   private static void aetheris$cloudFogOn(CallbackInfo ci) {
      CloudCull.fogSeen = true;
      CloudCull.fogOn = true;
   }

   @Inject(
      method = {"disableFog"},
      at = {@At("HEAD")}
   )
   private static void aetheris$cloudFogOff(CallbackInfo ci) {
      CloudCull.fogSeen = true;
      CloudCull.fogOn = false;
   }

   @Inject(
      method = {"setFog"},
      at = {@At("HEAD")}
   )
   private static void aetheris$cloudFogMode(int mode, CallbackInfo ci) {
      CloudCull.fogModeSeen = true;
      CloudCull.fogMode = mode;
   }

   @Inject(
      method = {"setFogStart"},
      at = {@At("HEAD")}
   )
   private static void aetheris$cloudFogStart(float start, CallbackInfo ci) {
      CloudCull.fogStartSeen = true;
      CloudCull.fogStart = start;
   }

   @Inject(
      method = {"setFogEnd"},
      at = {@At("HEAD")}
   )
   private static void aetheris$cloudFogEnd(float end, CallbackInfo ci) {
      CloudCull.fogEndSeen = true;
      CloudCull.fogEnd = end;
   }

   @Inject(
      method = {"alphaFunc"},
      at = {@At("HEAD")}
   )
   private static void aetheris$cloudAlphaFunc(int func, float ref, CallbackInfo ci) {
      CloudCull.alphaFuncSeen = true;
      CloudCull.alphaFunc = func;
      CloudCull.alphaRef = ref;
   }
}
