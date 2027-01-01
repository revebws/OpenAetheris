package dev.aetheris.mc189.mixin;

import dev.aetheris.mc189.replay.Replay;
import net.minecraft.unmapped.C_03140863;
import net.minecraft.unmapped.C_93187338;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_03140863.class})
public abstract class ExportTerrainMixin {
   @Unique
   private C_93187338 aetheris$camera;

   @ModifyArg(
      method = {"renderWorld"},
      index = 0,
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/renderer/RenderGlobal;cullChunks(Lnet/minecraft/client/renderer/culling/ICamera;F)V"
      )}
   )
   private C_93187338 aetheris$seenFrom(C_93187338 camera) {
      this.aetheris$camera = camera;
      return camera;
   }

   @Inject(
      method = {"renderWorld"},
      at = {@At(
         value = "INVOKE_STRING",
         args = {"ldc=prepareterrain"},
         target = "Lnet/minecraft/profiler/Profiler;endStartSection(Ljava/lang/String;)V"
      )}
   )
   private void aetheris$beforeTerrain(float partialTicks, long finishTimeNano, CallbackInfo ci) {
      Replay.beforeTerrain(this.aetheris$camera, partialTicks);
      this.aetheris$camera = null;
   }
}
