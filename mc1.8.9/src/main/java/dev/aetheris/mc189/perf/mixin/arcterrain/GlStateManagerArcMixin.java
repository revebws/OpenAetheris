package dev.aetheris.mc189.perf.mixin.arcterrain;

import dev.aetheris.mc189.arc.ArcTerrainBridge;
import net.minecraft.unmapped.C_37925375;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_37925375.class})
public abstract class GlStateManagerArcMixin {
   @Inject(
      method = {"alphaFunc"},
      at = {@At("HEAD")}
   )
   private static void aetheris$arcAlpha(int func, float ref, CallbackInfo ci) {
      ArcTerrainBridge.alphaRef = ref;
   }

   @Inject(
      method = {"setFog"},
      at = {@At("HEAD")}
   )
   private static void aetheris$arcFogMode(int mode, CallbackInfo ci) {
      ArcTerrainBridge.fogMode = mode;
   }

   @Inject(
      method = {"setFogStart"},
      at = {@At("HEAD")}
   )
   private static void aetheris$arcFogStart(float v, CallbackInfo ci) {
      ArcTerrainBridge.fogStart = v;
   }

   @Inject(
      method = {"setFogEnd"},
      at = {@At("HEAD")}
   )
   private static void aetheris$arcFogEnd(float v, CallbackInfo ci) {
      ArcTerrainBridge.fogEnd = v;
   }

   @Inject(
      method = {"setFogDensity"},
      at = {@At("HEAD")}
   )
   private static void aetheris$arcFogDensity(float v, CallbackInfo ci) {
      ArcTerrainBridge.fogDensity = v;
   }
}
