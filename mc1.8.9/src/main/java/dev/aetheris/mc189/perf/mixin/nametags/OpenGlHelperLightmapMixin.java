package dev.aetheris.mc189.perf.mixin.nametags;

import dev.aetheris.mc189.perf.limits.NameTagBatch;
import net.minecraft.unmapped.C_16155876;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({C_16155876.class})
public abstract class OpenGlHelperLightmapMixin {
   @Inject(
      method = {"setLightmapTextureCoords"},
      at = {@At("HEAD")}
   )
   private static void aetheris$trackLightmap(int target, float x, float y, CallbackInfo ci) {
      if (target == C_16155876.f_37399854) {
         NameTagBatch.onLightmapCoords(x, y);
      }
   }
}
