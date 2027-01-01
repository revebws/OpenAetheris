package dev.aetheris.mc189.perf.mixin.parallel;

import dev.aetheris.mc189.arc.ParallelEntities;
import net.minecraft.unmapped.C_16155876;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(
   value = {C_16155876.class},
   priority = 900
)
public abstract class OpenGlHelperParallelMixin {
   @Inject(
      method = {"setActiveTexture"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parActiveTexture(int unit, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"setClientActiveTexture"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parClientActiveTexture(int unit, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"setLightmapTextureCoords"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parLightmap(int unit, float x, float y, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }

   @Inject(
      method = {"glBlendFunc"},
      at = {@At("HEAD")}
   )
   private static void aetheris$parBlendFunc(int s, int d, int sa, int da, CallbackInfo ci) {
      if (ParallelEntities.window) {
         ParallelEntities.refuse();
      }
   }
}
